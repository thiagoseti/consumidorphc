package br.edu.pedagogia.consumidorphc.service;

import br.edu.pedagogia.consumidorphc.dto.FerramentaDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class ApiService {
    private final RestTemplate restTemplate = new RestTemplate();

    public List<FerramentaDTO> listarFerramentas() {
        String url = "http://localhost:8080/api/ferramentas";
        FerramentaDTO[] ferramentas =
                restTemplate.getForObject(url, FerramentaDTO[].class);

        return Arrays.asList(ferramentas);
    }
}
