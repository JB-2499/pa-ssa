package br.edu.upe.passa.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String DADOS_INVALIDOS = "Dados inválidos";
    private static final String ERRO_INTERNO = "Erro interno no servidor";

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> tratarViolacaoDeRestricao(ConstraintViolationException ex,
                                                              HttpServletRequest request) {
        List<ApiError.CampoInvalido> campos = ex.getConstraintViolations().stream()
                .map(v -> new ApiError.CampoInvalido(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return responder(HttpStatus.BAD_REQUEST, DADOS_INVALIDOS, request, campos);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> tratarIntegridade(DataIntegrityViolationException ex,
                                                      HttpServletRequest request) {
        // A mensagem do banco fica apenas no log, para não expor detalhes internos.
        log.warn("Violação de integridade em {} {}", request.getMethod(), request.getRequestURI(), ex);
        return responder(HttpStatus.CONFLICT,
                "A operação viola uma restrição de integridade dos dados", request, List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> tratarErroInesperado(Exception ex, HttpServletRequest request) {
        log.error("Erro não tratado em {} {}", request.getMethod(), request.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, ERRO_INTERNO, request, List.of());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<ApiError.CampoInvalido> campos = ex.getBindingResult().getAllErrors().stream()
                .map(this::paraCampo)
                .toList();
        ApiError corpo = ApiError.de(status, DADOS_INVALIDOS, caminho(request), campos);
        return handleExceptionInternal(ex, corpo, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {

        List<ApiError.CampoInvalido> campos = status.is5xxServerError()
                ? List.of()
                : ex.getParameterValidationResults().stream().flatMap(this::paraCampos).toList();
        String mensagem = status.is5xxServerError() ? ERRO_INTERNO : DADOS_INVALIDOS;
        ApiError corpo = ApiError.de(status, mensagem, caminho(request), campos);
        return handleExceptionInternal(ex, corpo, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex,
                                                             Object body,
                                                             HttpHeaders headers,
                                                             HttpStatusCode status,
                                                             WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("Erro {} em {}", status.value(), caminho(request), ex);
        }
        ApiError corpo = body instanceof ApiError apiError
                ? apiError
                : ApiError.de(status, mensagemPara(ex, status), caminho(request), List.of());
        return super.handleExceptionInternal(ex, corpo, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        if (ex.getCause() instanceof InvalidFormatException formato
                && formato.getTargetType() != null
                && formato.getTargetType().isEnum()) {
            String campo = formato.getPath().isEmpty()
                    ? "valor"
                    : formato.getPath().getLast().getPropertyName();
            String aceitos = Arrays.toString(formato.getTargetType().getEnumConstants());
            String mensagem = "Valor inválido para o campo '" + campo + "'. Valores aceitos: " + aceitos;

            ApiError corpo = ApiError.de(status, mensagem, caminho(request),
                    List.of(new ApiError.CampoInvalido(campo, "Valor inválido")));
            return handleExceptionInternal(ex, corpo, headers, status, request);
        }
        return super.handleHttpMessageNotReadable(ex, headers, status, request);
    }

    private String mensagemPara(Exception ex, HttpStatusCode status) {
        if (status.is5xxServerError()) {
            return ERRO_INTERNO;
        }
        return switch (ex) {
            case ResponseStatusException e when e.getReason() != null -> e.getReason();
            case HttpMessageNotReadableException _ -> "Corpo da requisição ausente ou malformado";
            case MethodArgumentTypeMismatchException e ->
                    "Valor inválido para o parâmetro '" + e.getName() + "'";
            case MissingServletRequestParameterException e ->
                    "Parâmetro obrigatório ausente: '" + e.getParameterName() + "'";
            case HttpRequestMethodNotSupportedException e ->
                    "Método " + e.getMethod() + " não permitido para este recurso";
            case HttpMediaTypeNotSupportedException _ -> "Tipo de conteúdo não suportado";
            case NoResourceFoundException _ -> "Recurso não encontrado";
            default -> "Não foi possível processar a requisição";
        };
    }

    private Stream<ApiError.CampoInvalido> paraCampos(ParameterValidationResult resultado) {
        if (resultado instanceof ParameterErrors erros) {
            return erros.getAllErrors().stream().map(this::paraCampo);
        }
        String parametro = resultado.getMethodParameter().getParameterName();
        return resultado.getResolvableErrors().stream()
                .map(erro -> new ApiError.CampoInvalido(parametro, erro.getDefaultMessage()));
    }

    private ApiError.CampoInvalido paraCampo(ObjectError erro) {
        String campo = erro instanceof FieldError fieldError ? fieldError.getField() : erro.getObjectName();
        return new ApiError.CampoInvalido(campo, erro.getDefaultMessage());
    }

    private ResponseEntity<ApiError> responder(HttpStatus status, String mensagem, HttpServletRequest request,
                                               List<ApiError.CampoInvalido> campos) {
        return ResponseEntity.status(status)
                .body(ApiError.de(status, mensagem, request.getRequestURI(), campos));
    }

    private String caminho(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> tratarAcessoNegado(AccessDeniedException ex, HttpServletRequest request) {
        return responder(HttpStatus.FORBIDDEN, "Você não tem permissão para acessar este recurso", request, List.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> tratarNaoAutenticado(AuthenticationException ex, HttpServletRequest request) {
        return responder(HttpStatus.UNAUTHORIZED, "Autenticação necessária ou credenciais inválidas", request, List.of());
    }
}