package musica;

/**
 * Um pedaço do texto (ex.: "C#:2", "a", ";") e o que a regra precisa saber sobre o que veio antes.
 * Carregar {@code anteriorEhNota} aqui evita que cada regra tenha de lembrar de zerar a flag no estado.
 */
public record ContextoChar(String pedaco, boolean anteriorEhNota) {

    /** Primeiro caractere do pedaço, usado para escolher a regra. */
    public char atual() {
        return pedaco.charAt(0);
    }
}
