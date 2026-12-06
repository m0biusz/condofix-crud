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
@RequestMapping("/api/unidades")
@Tag(name = "Unidades")
public class UnidadeController {
    private final CondoFixService service;
    public UnidadeController(CondoFixService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Cadastrar unidade")
    public ResponseEntity<UnidadeResponse> criar(@Valid @RequestBody UnidadeRequest request) {
        var result = service.criarUnidade(request);
        return ResponseEntity.created(URI.create("/api/unidades/" + result.id())).body(result);
    }
    @GetMapping
    @Operation(summary = "Listar unidades com paginação")
    public Page<UnidadeResponse> listar(@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable page) {
        return service.listarUnidades(page);
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar unidade")
    public UnidadeResponse buscar(@PathVariable Long id) { return service.buscarUnidade(id); }
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar unidade")
    public UnidadeResponse atualizar(@PathVariable Long id, @Valid @RequestBody UnidadeRequest request) {
        return service.atualizarUnidade(id, request);
    }
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir unidade sem vínculos")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluirUnidade(id);
        return ResponseEntity.noContent().build();
    }
}
