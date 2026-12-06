package br.edu.unoesc.condofix.api;

import java.net.URI;
import br.edu.unoesc.condofix.api.dto.*;
import br.edu.unoesc.condofix.service.CondoFixService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/condominios")
@Tag(name = "Condomínios")
public class CondominioController {
    private final CondoFixService service;
    public CondominioController(CondoFixService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Cadastrar condomínio")
    public ResponseEntity<CondominioResponse> criar(@Valid @RequestBody CondominioRequest request) {
        var result = service.criarCondominio(request);
        return ResponseEntity.created(URI.create("/api/condominios/" + result.id())).body(result);
    }
    @GetMapping
    @Operation(summary = "Listar condomínios com paginação")
    public Page<CondominioResponse> listar(@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable page) {
        return service.listarCondominios(page);
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar condomínio")
    public CondominioResponse buscar(@PathVariable Long id) { return service.buscarCondominio(id); }
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar condomínio")
    public CondominioResponse atualizar(@PathVariable Long id, @Valid @RequestBody CondominioRequest request) {
        return service.atualizarCondominio(id, request);
    }
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir condomínio sem vínculos")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluirCondominio(id);
        return ResponseEntity.noContent().build();
    }
}
