package org.diego.java.swing.jdbc.repositories;

import org.diego.java.swing.jdbc.db.ConnectionJDBC;
import org.diego.java.swing.jdbc.models.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductRepositorioImp implements ProductRepositorio{
    @Override
    public List<Product> findAll() {

        List<Product> products = new ArrayList<>();

        try(Connection conn = ConnectionJDBC.GetConnection();
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery("SELECT * FROM products");
        ){
            while (result.next()){
                Product nuevoP = new Product(
                        result.getLong("id"),
                        result.getString("name"),
                        result.getInt("price"),
                        result.getInt("Quantity"));
                products.add(nuevoP);
            }

        }catch (SQLException e){
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public Product findById(Long id) {
       Product product = null;

        try(Connection conn = ConnectionJDBC.GetConnection();
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM products as p WHERE p.id = ?");
        ){
            stmt.setLong(1,id);
            try(ResultSet result = stmt.executeQuery()) {
                while (result.next()) {
                    product = new Product(
                            result.getLong("id"),
                            result.getString("name"),
                            result.getInt("price"),
                            result.getInt("Quantity"));
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return  product;
    }

    @Override
    public Product save(Product product) {
        String sql="";
        boolean b= ((product.getId() != null) && (product.getId() > 0));

        if(b){
            sql = "UPDATE products SET  name=?,price=?,quantity=? WHERE id=?";
        }else{
            sql = "INSERT INTO products(name,price,quantity) VALUES (?,?,?)";
        }

        try(Connection conn = ConnectionJDBC.GetConnection();
            PreparedStatement prmt = conn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            prmt.setString(1,product.getName());
            prmt.setInt(2,product.getPrice());
            prmt.setInt(3,product.getQuantity());

            if(b){
                prmt.setLong(4,product.getId());
            }

            int affectRow = prmt.executeUpdate();
            if(( affectRow > 0 && product.getId() == null) || product.getId() ==0) {
                try (ResultSet rs = prmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        product.setId(rs.getLong(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return product;
    }

    @Override
    public void delete(Long id) {
        try(Connection conn = ConnectionJDBC.GetConnection();
            PreparedStatement prmt = conn.prepareStatement("DELETE FROM products WHERE id=?")){
            prmt.setLong(1,id);
            prmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
