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
@RequestMapping("/api/usuarios")
@Tag(name = "Usuários")
public class UsuarioController {
    private final CondoFixService service;
    public UsuarioController(CondoFixService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Cadastrar usuário")
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest request) {
        var result = service.criarUsuario(request);
        return ResponseEntity.created(URI.create("/api/usuarios/" + result.id())).body(result);
    }
    @GetMapping
    @Operation(summary = "Listar usuários com paginação")
    public Page<UsuarioResponse> listar(@ParameterObject @PageableDefault(size = 20, sort = "id") Pageable page) {
        return service.listarUsuarios(page);
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar usuário")
    public UsuarioResponse buscar(@PathVariable Long id) { return service.buscarUsuario(id); }
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        return service.atualizarUsuario(id, request);
    }
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir usuário sem vínculos")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluirUsuario(id);
        return ResponseEntity.noContent().build();
    }
}
