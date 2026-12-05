package br.edu.upe.passa.service.impl;

import br.edu.upe.passa.entity.TokenVerificacao;
import br.edu.upe.passa.entity.Usuario;
import br.edu.upe.passa.entity.dto.UsuarioPerfilRequestDTO;
import br.edu.upe.passa.entity.dto.UsuarioRequestDTO;
import br.edu.upe.passa.repository.UsuarioRepository;
import br.edu.upe.passa.security.AutorizacaoService;
import br.edu.upe.passa.service.TokenVerificacaoService;
import br.edu.upe.passa.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private static final List<String> SERIES_VALIDAS =
            List.of("9º Ano", "1ª Série", "2ª Série", "3ª Série");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AutorizacaoService autorizacao;
    private final TokenVerificacaoService tokenVerificacaoService;

    @Override
    @Transactional
    public Usuario criar(UsuarioRequestDTO dto) {
        validarSerie(dto.serie());

        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um usuário cadastrado com este email"
            );
        }

        if (usuarioRepository.existsByNomeUsuario(dto.nomeUsuario())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este nome de usuário já está em uso"
            );
        }

        Usuario usuario = new Usuario();
        usuario.setNomeUsuario(dto.nomeUsuario());
        usuario.setEmail(dto.email());
        usuario.setSenhaHash(passwordEncoder.encode(dto.senha()));
        usuario.setDataNascimento(dto.dataNascimento());
        usuario.setEscola(dto.escola());
        usuario.setSerie(dto.serie());
        usuario.setVerificado(false);

        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Integer id) {
        autorizacao.exigirDono(id);

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional
    public Usuario atualizar(Integer id, UsuarioPerfilRequestDTO dto) {
        Usuario usuario = buscarPorId(id);

        validarSerie(dto.serie());

        if (!usuario.getNomeUsuario().equals(dto.nomeUsuario())
                && usuarioRepository.existsByNomeUsuario(dto.nomeUsuario())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este nome de usuário já está em uso"
            );
        }

        usuario.setNomeUsuario(dto.nomeUsuario());
        usuario.setDataNascimento(dto.dataNascimento());
        usuario.setEscola(dto.escola());
        usuario.setSerie(dto.serie());

        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario confirmarEmail(String codigo) {
        TokenVerificacao token =
                tokenVerificacaoService.validar(codigo, "VERIFICACAO_EMAIL");

        Usuario usuario = buscarUsuarioDoToken(token);

        usuario.setVerificado(true);

        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario redefinirSenha(String codigo, String novaSenha) {
        TokenVerificacao token =
                tokenVerificacaoService.validar(codigo, "RESET_SENHA");

        Usuario usuario = buscarUsuarioDoToken(token);

        usuario.setSenhaHash(passwordEncoder.encode(novaSenha));

        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario trocarEmail(String codigo) {
        TokenVerificacao token =
                tokenVerificacaoService.validar(codigo, "TROCA_EMAIL");

        Integer usuarioId = token.getUsuario().getId();

        autorizacao.exigirDono(usuarioId);

        Usuario usuario = buscarUsuarioDoToken(token);

        String emailNovo = token.getEmailNovo();

        if (emailNovo == null || emailNovo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O token não possui um novo email associado"
            );
        }

        if (usuarioRepository.existsByEmail(emailNovo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um usuário cadastrado com este email"
            );
        }

        usuario.setEmail(emailNovo);

        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void deletar(Integer id) {
        Usuario usuario = buscarPorId(id);
        usuarioRepository.delete(usuario);
    }

    private Usuario buscarUsuarioDoToken(TokenVerificacao token) {
        Integer usuarioId = token.getUsuario().getId();

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário associado ao token não encontrado"
                ));
    }

    private void validarSerie(String serie) {
        if (!SERIES_VALIDAS.contains(serie)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Série inválida. Valores aceitos: " + SERIES_VALIDAS
            );
        }
    }
}