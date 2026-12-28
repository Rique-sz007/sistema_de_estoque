package entities;
import java.time.LocalDateTime;

public class StockMovement {
    private Integer id;
    private Product produto;
    private MovementType tipo;
    private int quantidade;
    private int estoqueAnterior;
    private  int estoquePosterior;
    private LocalDateTime data;

    public StockMovement(Product produto, MovementType tipo, int quantidade) {
        setProduto(produto);
        setTipo(tipo);
        setQuantidade(quantidade);

        this.data = LocalDateTime.now();

    }

    public Product getProduto() {
        return produto;
    }

    private void setProduto(Product produto) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser null");
        }
        this.produto = produto;
    }

    public MovementType getTipo() {
        return tipo;
    }

    private void setTipo(MovementType tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo não pode ser null");
        }
        this.tipo = tipo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    private void setQuantidade(int quantidade) {
        if (quantidade <= 0 ) {
            throw  new IllegalArgumentException("A quantidade deve ser maior que zero!");
        }
        this.quantidade = quantidade;
    }

    public int getEstoqueAnterior() {
        return estoqueAnterior;
    }

    private void setEstoqueAnterior(int estoqueAnterior) {
        if ( estoqueAnterior < 0 ) {
            throw new IllegalArgumentException("O Estoque Anterior não pode ser negativo!");
        }
        this.estoqueAnterior = estoqueAnterior;
    }

    public int getEstoquePosterior() {
        return estoquePosterior;
    }

    public Integer getId() {
        return id;
    }

    public LocalDateTime getData() {
        return data;
    }

    private void setEstoquePosterior(int estoquePosterior) {
        if (estoquePosterior < 0) {
            throw new IllegalArgumentException("O estoque posterior não pode ser negativo!");
        }

        this.estoquePosterior = estoquePosterior;
    }
    private void validarEstoque (int estoqueAnterior, int estoquePosterior) {
        if (estoqueAnterior < 0 || estoquePosterior < 0) {
            throw new IllegalArgumentException("O estoque não pode ser negativo.");
        }
            if (tipo == MovementType.ENTRADA) {
                if (estoquePosterior != estoqueAnterior + quantidade) {
                    throw new IllegalArgumentException("O estoque posterior esta incorreto para uma entrada.");
                }
            } else if (tipo == MovementType.SAIDA) {
                if (estoquePosterior != estoqueAnterior - quantidade) {
                    throw new IllegalArgumentException("O estoque está incorreto para uma saída.");
                }
            }

    }

    public void definirEstoques(int estoqueAnterior, int estoquePosterior) {
        validarEstoque(estoqueAnterior, estoquePosterior);

        setEstoqueAnterior(estoqueAnterior);
        setEstoquePosterior(estoquePosterior);
    }
}
