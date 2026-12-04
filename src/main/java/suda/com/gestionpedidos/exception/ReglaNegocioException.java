package suda.com.gestionpedidos.exception;

import org.springframework.http.HttpStatus;

public class ReglaNegocioException extends RuntimeException {
    private final HttpStatus estadoHttp;

    public ReglaNegocioException(String mensaje, HttpStatus estadoHttp) {
        super(mensaje);
        this.estadoHttp = estadoHttp;
    }

    public HttpStatus getEstadoHttp() { return estadoHttp; }
}
