package ru.mirea.fitness.backend.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import ru.mirea.fitness.backend.dto.CsvImportResponse;
import ru.mirea.fitness.backend.service.ClientCsvService;

@RestController
@RequestMapping("/api/clients/csv")
public class ClientCsvController {

    private final ClientCsvService clientCsvService;

    public ClientCsvController(ClientCsvService clientCsvService) {
        this.clientCsvService = clientCsvService;
    }

    @GetMapping(
            value = "/export",
            produces = "text/csv"
    )
    public ResponseEntity<byte[]> exportCsv() {
        byte[] csv = clientCsvService.exportActiveClients();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(
                MediaType.parseMediaType("text/csv; charset=UTF-8")
        );
        headers.setContentDispositionFormData(
                "attachment",
                "clients.csv"
        );

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(csv);
    }

    @PostMapping(
            value = "/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public CsvImportResponse importCsv(
            @RequestParam("file") MultipartFile file
    ) {
        return clientCsvService.importClients(file);
    }
}