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
@RequestMapping("/api/categorias")
@Tag(name = "Categorias")
public class CategoriaController {
    private final CondoFixService service;
    public CategoriaController(CondoFixService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Cadastrar categoria")
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest request) {
        var result = service.criarCategoria(request);
        return ResponseEntity.created(URI.create("/api/categorias/" + result.id())).body(result);
    }
    @GetMapping
    @Operation(summary = "Listar categorias com paginação")
    public Page<CategoriaResponse> listar(@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable page) {
        return service.listarCategorias(page);
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar categoria")
    public CategoriaResponse buscar(@PathVariable Long id) { return service.buscarCategoria(id); }
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar categoria")
    public CategoriaResponse atualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
        return service.atualizarCategoria(id, request);
    }
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir categoria sem chamados")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluirCategoria(id);
        return ResponseEntity.noContent().build();
    }
}
