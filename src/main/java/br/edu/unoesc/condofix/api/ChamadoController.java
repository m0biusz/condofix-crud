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
@RequestMapping("/api/chamados")
@Tag(name = "Chamados")
public class ChamadoController {
    private final CondoFixService service;
    public ChamadoController(CondoFixService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Abrir chamado", description = "Inicia com status ABERTO, prioridade NORMAL e visibilidade PRIVADO")
    public ResponseEntity<ChamadoResponse> criar(@Valid @RequestBody ChamadoCreateRequest request) {
        var result = service.criarChamado(request);
        return ResponseEntity.created(URI.create("/api/chamados/" + result.id())).body(result);
    }
    @GetMapping
    @Operation(summary = "Listar chamados com paginação")
    public Page<ChamadoResponse> listar(@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable page) {
        return service.listarChamados(page);
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar chamado")
    public ChamadoResponse buscar(@PathVariable Long id) { return service.buscarChamado(id); }
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar chamado", description = "Permite avançar o status uma etapa por vez")
    public ChamadoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ChamadoUpdateRequest request) {
        return service.atualizarChamado(id, request);
    }
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir chamado")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluirChamado(id);
        return ResponseEntity.noContent().build();
    }
}
