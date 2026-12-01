package reproducao;

/**
 * O que o controlador precisa de um "tocador" de música. Existe para o controlador não depender do JFugue
 * e poder ser testado sem placa de som. Cada música tocada usa uma instância nova.
 */
public interface MotorDeSom {

    /** Toca a música (sintaxe JFugue) e só retorna quando ela acaba ou é interrompida. */
    void tocar(String musica);

    /** Faz o {@link #tocar} em andamento retornar. */
    void interromper();

    void pausar();

    void retomar();

    boolean estaTocando();

    /** Pausado e ainda possível de retomar. */
    boolean podeRetomar();

    /** Fração já tocada, de 0.0 a 1.0. */
    double fracaoTocada();

    /** Multiplica a velocidade em relação ao andamento da música (1.0 = normal). */
    void ajustarFatorTempo(float fator);
}

