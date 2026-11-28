package services;

import dao.ProductDAO;
import entities.Product;
import exceptions.CategoryNotFoundException;
import exceptions.ProductAlreadyExistsException;

import java.sql.SQLException;
import java.util.List;

public class ProductService {
    private ProductDAO productDAO;


    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;

    }
    public void cadastrarProduto(Product produto)  throws SQLException, ProductAlreadyExistsException, CategoryNotFoundException {
        try {
            productDAO.inserir(produto);
        }
        catch (SQLException e) {
            if (e.getErrorCode() == 1452) {
                throw new CategoryNotFoundException("A categoria informada não existe. Verifique o cadastro.");
            }
            else if (e.getErrorCode() == 1062) {
                throw new ProductAlreadyExistsException("Esse produto já foi cadastrado!");
                }
            else {
                throw e;
            }

            }
        }

        public List<Product> listarProduto() throws SQLException  {
        return productDAO.products();
        }
        public int atualizarProduto(Product produto) throws SQLException, ProductAlreadyExistsException, CategoryNotFoundException {

        try {
            return productDAO.update(
                    produto.getId(),
                    produto.getCodigo(),
                    produto.getNome(),
                    produto.getPreco(),
                    produto.getEstoque(),
                    produto.getCategoria().getId());
        }
        catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ProductAlreadyExistsException("Esse produto já foi cadastrado!");
            }
            else if (e.getErrorCode() == 1452) {
                throw new CategoryNotFoundException("A categoria informada não existe. Verifique o cadastro.");
            }
            else {
                throw e;
            }
        }
    }
      public int excluirProduto (Integer id) throws SQLException {
             return productDAO.delete(id);
    }




    }



