package ru.mirea.fitness.backend.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import ru.mirea.fitness.backend.dto.ClientRequest;
import ru.mirea.fitness.backend.dto.ClientResponse;
import ru.mirea.fitness.backend.dto.CsvImportResponse;
import ru.mirea.fitness.backend.entity.Client;
import ru.mirea.fitness.backend.repository.ClientRepository;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ClientCsvService {

    private static final int MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final int MAX_ROWS = 5000;

    private static final Set<String> REQUIRED_HEADERS = Set.of(
            "fullName",
            "email",
            "phone",
            "birthDate"
    );

    private final ClientRepository clientRepository;
    private final ClientService clientService;

    public ClientCsvService(
            ClientRepository clientRepository,
            ClientService clientService
    ) {
        this.clientRepository = clientRepository;
        this.clientService = clientService;
    }

    public byte[] exportActiveClients() {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setHeader(
                        "fullName",
                        "email",
                        "phone",
                        "birthDate"
                )
                .build();

        try (
                StringWriter writer = new StringWriter();
                CSVPrinter printer = new CSVPrinter(writer, format)
        ) {
            List<Client> clients = clientRepository.findByArchivedFalse();

            for (Client client : clients) {
                printer.printRecord(
                        client.getFullName(),
                        client.getEmail(),
                        client.getPhone(),
                        client.getBirthDate()
                );
            }

            printer.flush();
            byte[] csvBytes = writer.toString().getBytes(StandardCharsets.UTF_8);

            byte[] bom = new byte[] {
                    (byte) 0xEF,
                    (byte) 0xBB,
                    (byte) 0xBF
            };

            byte[] result = new byte[bom.length + csvBytes.length];

            System.arraycopy(bom, 0, result, 0, bom.length);
            System.arraycopy(csvBytes, 0, result, bom.length, csvBytes.length);

            return result;

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Не удалось сформировать CSV-файл",
                    exception
            );
        }
    }

    public CsvImportResponse importClients(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "CSV-файл не должен быть пустым"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Размер CSV-файла не должен превышать 5 МБ"
            );
        }

        String csvContent;

        try {
            csvContent = new String(
                    file.getBytes(),
                    StandardCharsets.UTF_8
            );

            // Удаляем UTF-8 BOM, если файл сохранён с ним.
            if (!csvContent.isEmpty()
                    && csvContent.charAt(0) == '\uFEFF') {
                csvContent = csvContent.substring(1);
            }

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Не удалось прочитать CSV-файл",
                    exception
            );
        }

        char delimiter = csvContent.lines()
                .findFirst()
                .map(header -> header.contains(";") ? ';' : ',')
                .orElse(',');

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(delimiter)
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();

        List<String> errors = new ArrayList<>();
        int totalRows = 0;
        int importedRows = 0;

        try (
                CSVParser parser = CSVParser.parse(
                        new StringReader(csvContent),
                        format
                )
        ) {
            Map<String, Integer> headers = parser.getHeaderMap();

            if (headers == null
                    || !headers.keySet().containsAll(REQUIRED_HEADERS)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "CSV должен содержать заголовки: "
                                + "fullName,email,phone,birthDate"
                );
            }

            for (CSVRecord record : parser) {
                totalRows++;

                if (totalRows > MAX_ROWS) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "В CSV-файле допускается не более 5000 строк"
                    );
                }

                long csvLine = record.getRecordNumber() + 1;

                try {
                    String fullName = record.get("fullName").trim();
                    String email = record.get("email").trim();
                    String phone = record.get("phone").trim();
                    String birthDateValue = record.get("birthDate").trim();

                    if (fullName.isBlank()
                            || email.isBlank()
                            || phone.isBlank()
                            || birthDateValue.isBlank()) {
                        throw new IllegalArgumentException(
                                "Все поля должны быть заполнены"
                        );
                    }

                    LocalDate birthDate = LocalDate.parse(birthDateValue);

                    ClientRequest request = new ClientRequest(
                            fullName,
                            email,
                            phone,
                            birthDate
                    );

                    ClientResponse created = clientService.create(request);

                    if (created != null) {
                        importedRows++;
                    }

                } catch (DateTimeParseException exception) {
                    errors.add(
                            "Строка " + csvLine
                                    + ": дата рождения должна быть "
                                    + "в формате yyyy-MM-dd"
                    );

                } catch (ResponseStatusException exception) {
                    errors.add(
                            "Строка " + csvLine + ": "
                                    + exception.getReason()
                    );

                } catch (IllegalArgumentException exception) {
                    errors.add(
                            "Строка " + csvLine + ": "
                                    + exception.getMessage()
                    );

                } catch (RuntimeException exception) {
                    errors.add(
                            "Строка " + csvLine
                                    + ": не удалось создать клиента "
                                    + "(проверьте данные и уникальность email)"
                    );
                }
            }

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Не удалось разобрать CSV-файл",
                    exception
            );
        }

        return new CsvImportResponse(
                totalRows,
                importedRows,
                totalRows - importedRows,
                errors
        );
    }
}