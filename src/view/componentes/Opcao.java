package view.componentes;

/**
 * Item de um combo ou de uma lista: um id (que o Controller usa) e um texto
 * (que o usuário vê). Assim a View não precisa conhecer as classes do Model.
 */
public class Opcao {

    private final int id;
    private final String texto;

    public Opcao(int id, String texto) {
        this.id = id;
        this.texto = texto;
    }

    public int getId() { return id; }
    public String getTexto() { return texto; }

    @Override
    public String toString() { return texto; }   // é isso que o JComboBox mostra

    @Override
    public boolean equals(Object o) {
        return o instanceof Opcao && ((Opcao) o).id == id;
    }

    @Override
    public int hashCode() { return id; }
}
