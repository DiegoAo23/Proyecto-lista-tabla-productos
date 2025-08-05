package org.diego.java.swing.jdbc;

import org.diego.java.swing.jdbc.models.Product;
import org.diego.java.swing.jdbc.repositories.ProductRepositorio;
import org.diego.java.swing.jdbc.repositories.ProductRepositorioImp;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class JdbcSwingCrudProyect extends JFrame {

    /**
     * Crea los atributos Container p para realizar los cambios en el label principal
     * los TextField para los datos de name, price y quantity que ingresara el usuario
     * y el objeto de la inner clas ProductTableModel para entregarlo al objeto JTable
     */
    private Container p;
    private JTextField nameField = new JTextField();
    private JTextField priceField = new JTextField();
    private JTextField quantityField = new JTextField();
    private ProductTableModel tableModel = new ProductTableModel();
    private ProductRepositorio productRepository;

    //Creamos un atributo para guardar el valor del id
    private Long id=0L;
    private int row=0;

    public JdbcSwingCrudProyect() {
        /*Le damos un nombre a la ventana padre,
         damos la referencia de la ventana padre al contenedor p
        y le damos un layout con sus medidas horizontales y verticales
         */
        super("Swing: GUI con Base de Datos SQL");
        this.p = getContentPane();
        p.setLayout(new BorderLayout(20, 10));

        /*Creamos un nuevo panel para el formulario y le damos layout y border
         */
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 20, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        /*Creamos las etiquetas ´Nombre´,´Precio´ y ´Cantidad´
        con sus respectivos espacios de texto y las agregamos al formPanel
         */
        formPanel.add(new JLabel("Nombre: "));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Precio: "));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Cantidad: "));
        formPanel.add(quantityField);
        formPanel.add(new JLabel());

        //Creamos el boton guardar y lo agregamos al formPanel
        JButton buttonSave = new JButton("Guardar");
        formPanel.add(buttonSave);

        //Añadimos una acción al boton guardar mediante una expresión lamda
        buttonSave.addActionListener(e -> {

            //Crea variables locales para manipular los datos ingresados en los campos de la información
            String name = nameField.getText();
            int price=0;
            int quantity=0;

            try {
                price = Integer.parseInt(priceField.getText());
                quantity = Integer.parseInt(quantityField.getText());
            } catch (NumberFormatException ex) {}

            List<String> errors = new ArrayList<>();

            if(name.isBlank()){
                errors.add("Debe ingrear el nombre");
            }
            if (price <= 0){
                errors.add("El precio es cero y numerico");
            }

            if(quantity <= 0){
                errors.add("El cantidad es requerida");
            }

            if (!errors.isEmpty()){
                JOptionPane.showMessageDialog(null,errors.toArray(),
                        "Error en la validacion",JOptionPane.ERROR_MESSAGE);
            }
            Product productDb = productRepository.save(new Product(id==0?null:id,name,price,quantity));

            //Crea un Array de tipo Object para poder registrar los datos suministrados si el id no ha sido creado
            if(id == 0) {
                Object[] product = new Object[]{productDb.getId(),name, price, quantity,"Remove"};

                //LLama a la lista de 'filas' para poder guardar los datos por fila
                tableModel.getRows().add(product);

                //Avisa a la Jtable para que actualize su informacion y asi poder visualizarla
                tableModel.fireTableDataChanged();

                //Visualizamos los datos en la consola
                System.out.println(product[0]);
                System.out.println(product[1]);
                System.out.println(product[2]);
            } else if(id > 0){
                tableModel.setValueAt(id,row,0);
                tableModel.setValueAt(name,row,1);
                tableModel.setValueAt(price,row,2);
                tableModel.setValueAt(quantity,row,3);
            }
            reset();

        });

        //Creamos el panel de la tabla
        JPanel tablePanel = new JPanel(new FlowLayout());

        //Creamos la tabla y le damos el modelo antes creado en los atributos globales
        JTable jTable = new JTable();
        jTable.setModel(this.tableModel);

        //Creamos un evento hacia el raton con la clase Mouse Adapter
        jTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                row = jTable.rowAtPoint(e.getPoint());
                int column = jTable.columnAtPoint(e.getPoint());

                if (row > -1 && column == 4){
                    int option = JOptionPane.showConfirmDialog(null,"Esta seguro que desea eliminar el registro"+
                            tableModel.getValueAt(row,1).toString()
                            +"?","Cuidado Elimniar item",JOptionPane.OK_CANCEL_OPTION,JOptionPane.QUESTION_MESSAGE);

                    if(option == JOptionPane.OK_OPTION){
                        productRepository.delete(id);
                        tableModel.getRows().remove(row);
                        tableModel.fireTableDataChanged();
                    }
                    reset();
                }

                if(row > -1 && column > -1){
                    id = (Long)tableModel.getValueAt(row,0);
                    nameField.setText(tableModel.getValueAt(row,1).toString());
                    priceField.setText(tableModel.getValueAt(row,2).toString());
                    quantityField.setText(tableModel.getValueAt(row,3).toString());
                }
            }
        });

        //Crea una barra de desplazamiento y se la añade a la tabla
        JScrollPane scroll = new JScrollPane(jTable);

        //Añaden el scroll y la tabla al panel de la tabla
        tablePanel.add(scroll);

        //Añaden el panel de la tabla y el panel del formulario en el contenedor principal
        p.add(tablePanel, BorderLayout.SOUTH);
        p.add(formPanel, BorderLayout.NORTH);

        //Le dan un tamaño dinamico, visibilidad, y cerrado al pulsar la X
        pack();
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

    }

    private void reset() {
        id = 0L;
        row = -1;

        //Limpiamos los campos de información
        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
    }

    //Inner class responsable de la creacion del modelo de la tabla
    private class ProductTableModel extends AbstractTableModel {

        //Creamos un String Arrays de columnas con el nombre de los campos y filas donde se guardaran los datos
        private String[] columns = new String[]{"Id", "Nombre", "Precio", "Cantidad","Delete"};
        private List<Object[]> rows = new ArrayList<>();

        public ProductTableModel() {
             productRepository = new ProductRepositorioImp();
            List<Product> products = productRepository.findAll();
            for (Product pr : products){
                Object[] rows = {pr.getId(),pr.getName(),pr.getPrice(),pr.getQuantity(),"remove"};
                this.rows.add(rows);
            }
        }

        //Envia el objeto List con las filas
        public List<Object[]> getRows() {
            return rows;
        }

        //Envia un numero entero correspondiente al numero de filas hasta ese momento
        @Override
        public int getRowCount() {
            return this.rows.size();
        }

        //Envia un numero entero correspondiente al numer de columnas hasta ese momento
        @Override
        public int getColumnCount() {
            return columns.length;
        }

        //Envia el registro especificado por el numero de filas y columnas
        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            return rows.get(rowIndex)[columnIndex];
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
             rows.get(rowIndex)[columnIndex] = aValue;
             fireTableCellUpdated(rowIndex,columnIndex);
        }

        //Envia el nombre de la columna que especifique el numero de column
        @Override
        public String getColumnName(int column) {
            return columns[column];
        }
    }
    public static void main(String[] args) {

        //Crea un objeto de la clase para llamar al constructor y visualizar las ventanas
        new JdbcSwingCrudProyect();
    }
}
