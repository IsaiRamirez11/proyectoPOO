package interfaces;

import modelo.Usuario;

/** Recibe la sesión elegida desde la pantalla de acceso. */
public interface LoginListener {
    void sesionIniciada(Usuario usuario);
}
