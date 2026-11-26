import java.awt.BorderLayout;
import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.io.IOException;
import java.util.List;

import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.BitmapEncoder.BitmapFormat;
import org.knowm.xchart.style.Styler;

import java.util.HashMap;
import java.util.Map;

class Producto {
    String id, categoria, nombre;
    double precioVenta, costo;
    int inventarioActual, limiteInventario;

    public boolean necesitaReabastecimiento() {
        return this.inventarioActual <= this.limiteInventario;
    }

    public double calcularGananciaUnitaria() {
        return this.precioVenta - this.costo;
    }
}

class Venta {
    String id, fecha, diaSemana, categoria, producto;
    int unidades;
    double precioVenta, costoVenta;

    public double calcularIngreso() {
        return this.unidades * this.precioVenta;
    }

    public double calcularGanancia() {
        return this.unidades * (this.precioVenta - this.costoVenta);
    }
}

public class VisorCSV {

    private static int MAX_PRODUCTOS = 80;
    private static int MAX_VENTAS = 80;
    private static String[] CATEGORIAS = {"Lácteos", "Embutidos", "Abarrotes", "Bebidas"};

    public static boolean categoriaValida(String categoria) {
        return Arrays.asList(CATEGORIAS).contains(categoria);
    }

    public static Producto crearProducto(String nuevoId, String nuevaCategoria, String nuevoNombre, double nuevoPrecio, double nuevoCosto, int nuevoInventario, int nuevoLimite) {
        Producto p = new Producto();
        p.id = nuevoId;
        p.categoria = nuevaCategoria;
        p.nombre = nuevoNombre;
        p.precioVenta = nuevoPrecio;
        p.costo = nuevoCosto;
        p.inventarioActual = nuevoInventario;
        p.limiteInventario = nuevoLimite;
        return p;
    }

    public static Venta crearVenta(String nuevoId, String nuevaFecha, String nuevoDia, String nuevaCategoria, String nuevoProducto, int nuevasUnidades, double nuevoPrecio, double nuevoCosto) {
        Venta v = new Venta();
        v.id = nuevoId;
        v.fecha = nuevaFecha;
        v.diaSemana = nuevoDia;
        v.categoria = nuevaCategoria;
        v.producto = nuevoProducto;
        v.unidades = nuevasUnidades;
        v.precioVenta = nuevoPrecio;
        v.costoVenta = nuevoCosto;
        return v;
    }

    // PASO 1: leer el archivo y convertir cada renglón en un objeto Producto dentro de la lista.
    public static void cargarProductosCSV(File archivo, ArrayList<Producto> listaProductos) {
        try {
            Scanner lector = new Scanner(archivo, "UTF-8");
            boolean esEncabezado = true;
            while (lector.hasNextLine()) {
                String linea = lector.nextLine();
                if (esEncabezado) {
                    esEncabezado = false; // el primer renglón solo trae los nombres de columnas; se salta
                } else if (linea.length() > 0) {
                    String[] c = linea.split(","); // split(",") parte el renglón en columnas: c[0] = id, c[1] = categoría, etc.
                    // Integer.parseInt y Double.parseDouble convierten el texto de cada columna en número
                    Producto p = crearProducto(c[0], c[1], c[2], Double.parseDouble(c[3]), Double.parseDouble(c[4]), Integer.parseInt(c[5]), Integer.parseInt(c[6]));
                    listaProductos.add(p);
                }
            }
            lector.close(); 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Hubo un error para leer el archivo.");
        }
    }

    // PASO 2: pasar la lista al modelo de la tabla (cada Producto se convierte en una fila).
    public static void llenarTablaProductos(DefaultTableModel modelo, ArrayList<Producto> listaProductos) {
        modelo.setRowCount(0); // borra las filas anteriores para no duplicar al abrir otro archivo
        for (int i = 0; i < listaProductos.size(); i++) {
            Producto p = listaProductos.get(i);
            Object[] fila = {p.id, p.categoria, p.nombre, p.precioVenta, p.costo, p.inventarioActual, p.limiteInventario};
            modelo.addRow(fila); // agrega la fila al final de la tabla
        }
    }

    public static void cargarVentasCSV(File archivo, ArrayList<Venta> listaVentas) {
        try {
            Scanner lector = new Scanner(archivo, "UTF-8");
            boolean esEncabezado = true;
            while (lector.hasNextLine()) {
                String linea = lector.nextLine();
                if (esEncabezado) {
                    esEncabezado = false;
                } else if (linea.length() > 0) {
                    String[] c = linea.split(",");
                    Venta v = crearVenta(c[0], c[1], c[2], c[3], c[4], Integer.parseInt(c[5]), Double.parseDouble(c[6]), Double.parseDouble(c[7]));
                    listaVentas.add(v);
                }
            }
            lector.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Hubo un error para leer el archivo.");
        }
    }
    public static void generarGraficaIngreso(ArrayList<Venta> listaVentas) {
        
        Map<String, Double> ingresosPorProducto = new HashMap<>();
        
        for (int i = 0; i < listaVentas.size(); i++) {
            Venta v = listaVentas.get(i);

            if (ingresosPorProducto.get(v.producto) != null) {
                ingresosPorProducto.put(v.producto, ingresosPorProducto.get(v.producto) + v.calcularIngreso());

            } else {
                ingresosPorProducto.put(v.producto, v.calcularIngreso());
            }
        }
        List<String> productos = new ArrayList<>(ingresosPorProducto.keySet());
        List<Double> ingresos = new ArrayList<>(ingresosPorProducto.values());
    
        CategoryChart chart = new CategoryChartBuilder()
                .width(950)
                .height(600)
                .title("Ingresos por Producto")
                .xAxisTitle("Productos")
                .yAxisTitle("Ingreso Total (MXN)")
                .theme(Styler.ChartTheme.Matlab)
                .build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        chart.getStyler().setLabelsVisible(true);
        chart.getStyler().setYAxisMin(0.0);

        chart.addSeries("Ingresos", productos, ingresos);
        new SwingWrapper<>(chart).displayChart();
        JFrame ventanaGrafica = new SwingWrapper<>(chart).displayChart();
        ventanaGrafica.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        
    }

    public static void generarGraficaInventario(ArrayList<Producto> listaProductos) {
        
        List<String> nombres = new ArrayList<>();
        List<Integer> inventarios = new ArrayList<>();
        List<Integer> limites = new ArrayList<>();

        for (int i = 0; i < listaProductos.size(); i++) {
            Producto p = listaProductos.get(i);
            if (p.necesitaReabastecimiento()) {   
                nombres.add(p.nombre);
                inventarios.add(p.inventarioActual);
                limites.add(p.limiteInventario);
            }
        }
        if (nombres.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay productos en alerta: todos superan su límite de inventario.");
            return;
        }

        CategoryChart chart = new CategoryChartBuilder()
                .width(950)
                .height(600)
                .title("Inventario actual frente al límite")
                .xAxisTitle("Productos en alerta")
                .yAxisTitle("Unidades")
                .theme(Styler.ChartTheme.Matlab)
                .build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        chart.getStyler().setLabelsVisible(true);
        chart.getStyler().setYAxisMin(0.0);

        chart.addSeries("Inventario actual", nombres, inventarios);
        chart.addSeries("Límite de inventario", nombres, limites);
        JFrame ventanaGrafica = new SwingWrapper<>(chart).displayChart();
        ventanaGrafica.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    }

    public static void llenarTablaVentas(DefaultTableModel modelo, ArrayList<Venta> listaVentas) {
        modelo.setRowCount(0);
        for (int index = 0; index < listaVentas.size(); index++) {
            Venta v = listaVentas.get(index);
            Object[] fila = {v.id, v.fecha, v.diaSemana, v.categoria, v.producto, v.unidades, v.precioVenta, v.costoVenta, v.calcularIngreso()};
            modelo.addRow(fila);
        }
    }

    public static String generarSiguienteIdProducto(ArrayList<Producto> listaProductos) {
        int max = 0;
        for (int i = 0; i < listaProductos.size(); i++) {
            Producto p = listaProductos.get(i);
            if (p.id.startsWith("PROD-")) {
                int num = Integer.parseInt(p.id.substring(5));
                if (num > max) {
                    max = num;
                }
            }
        }
        return "PROD-" + (max + 1);
    }

    public static void agregarProducto(JFrame ventana, ArrayList<Producto> listaProductos, DefaultTableModel modeloProductos) {
        if (listaProductos.size() >= MAX_PRODUCTOS) {
            JOptionPane.showMessageDialog(ventana, "El catálogo está lleno (máximo " + MAX_PRODUCTOS + " productos).");
        } else {
            String categoria;
            boolean categoriaOk;
            do {
                categoriaOk = false;
                categoria = JOptionPane.showInputDialog(ventana, "Ingrese categoría (Lácteos, Embutidos, Abarrotes, Bebidas): ");
                if (categoria == null) return;

                categoria = categoria.trim();
                if (categoria.length() == 0) {
                    JOptionPane.showMessageDialog(ventana, "El texto no puede estar vacío.");
                } else if (categoria.contains(",")) {
                    JOptionPane.showMessageDialog(ventana, "El texto no puede contener comas.");
                } else if (!categoriaValida(categoria)) {
                    JOptionPane.showMessageDialog(ventana, "La categoría debe ser Lácteos, Embutidos, Abarrotes o Bebidas.");
                } else {
                    categoriaOk = true;
                }
            } while (!categoriaOk);

            String nombre;
            boolean nombreOk;
            do {
                nombreOk = false;
                nombre = JOptionPane.showInputDialog(ventana, "Ingrese nombre del producto: ");
                if (nombre == null) return;

                nombre = nombre.trim();
                if (nombre.length() == 0) {
                    JOptionPane.showMessageDialog(ventana, "El texto no puede estar vacío.");
                } else if (nombre.contains(",")) {
                    JOptionPane.showMessageDialog(ventana, "El texto no puede contener comas.");
                } else {
                    nombreOk = true;
                }
            } while (!nombreOk);

            double precioVenta;
            do {
                String entrada = JOptionPane.showInputDialog(ventana, "Ingrese precio de venta: ");
                if (entrada == null) return;
                try {
                    precioVenta = Double.parseDouble(entrada.trim());
                    if (precioVenta < 0) {
                        JOptionPane.showMessageDialog(ventana, "El precio no puede ser negativo.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(ventana, "Por favor, ingrese un número válido para el precio.");
                    precioVenta = -1;
                }
            } while (precioVenta < 0);

            double costo;
            do {
                String entrada = JOptionPane.showInputDialog(ventana, "Ingrese costo: ");
                if (entrada == null) return;
                try {
                    costo = Double.parseDouble(entrada.trim());
                    if (costo < 0) {
                        JOptionPane.showMessageDialog(ventana, "El costo no puede ser negativo.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(ventana, "Por favor, ingrese un número válido para el costo.");
                    costo = -1;
                }
            } while (costo < 0);

            int inventarioActual;
            do {
                String entrada = JOptionPane.showInputDialog(ventana, "Ingrese inventario actual: ");
                if (entrada == null) return;
                try {
                    inventarioActual = Integer.parseInt(entrada.trim());
                    if (inventarioActual < 0) {
                        JOptionPane.showMessageDialog(ventana, "El inventario no puede ser negativo.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(ventana, "Por favor, ingrese un número entero válido para el inventario.");
                    inventarioActual = -1;
                }
            } while (inventarioActual < 0);

            int limiteInventario;
            do {
                String entrada = JOptionPane.showInputDialog(ventana, "Ingrese límite de inventario: ");
                if (entrada == null) return;
                try {
                    limiteInventario = Integer.parseInt(entrada.trim());
                    if (limiteInventario < 0) {
                        JOptionPane.showMessageDialog(ventana, "El límite de inventario no puede ser negativo.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(ventana, "Por favor, ingrese un número válido para el límite de inventario.");
                    limiteInventario = -1;
                }
            } while (limiteInventario < 0);

            String nuevoId = generarSiguienteIdProducto(listaProductos);
            Producto nuevoProducto = crearProducto(nuevoId, categoria, nombre, precioVenta, costo, inventarioActual, limiteInventario);
            listaProductos.add(nuevoProducto);
            Object[] fila = {nuevoProducto.id, nuevoProducto.categoria, nuevoProducto.nombre, nuevoProducto.precioVenta, nuevoProducto.costo, nuevoProducto.inventarioActual, nuevoProducto.limiteInventario};
            modeloProductos.addRow(fila);
        }
    }

    public static void eliminarProducto(JFrame ventana, ArrayList<Producto> listaProductos, DefaultTableModel modeloProductos) {
        Producto producto = null;
        int indice = -1;
        do {
            String clave = JOptionPane.showInputDialog(ventana, "Ingrese el ID o nombre del producto a eliminar: ");
            if (clave == null) return;

            clave = clave.trim();
            if (clave.length() == 0) {
                JOptionPane.showMessageDialog(ventana, "El texto no puede estar vacío.");
            } else if (clave.contains(",")) {
                JOptionPane.showMessageDialog(ventana, "El texto no puede contener comas.");
            } else {
                for (int i = 0; i < listaProductos.size(); i++) {
                    Producto p = listaProductos.get(i);
                    if (p.id.equalsIgnoreCase(clave) || p.nombre.equalsIgnoreCase(clave)) {
                        producto = p;
                        indice = i;
                        break;
                    }
                }
                if (producto == null) {
                 JOptionPane.showMessageDialog(ventana, "No se encontró un producto con el ID o nombre proporcionado.");
                }
            }
        } while (producto == null);

        int confirmacion = JOptionPane.showConfirmDialog(ventana, "¿Está seguro de eliminar el producto " + producto.nombre + "?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            listaProductos.remove(indice);
            modeloProductos.removeRow(indice);
            JOptionPane.showMessageDialog(ventana, "Producto eliminado correctamente.");
        } else {
            JOptionPane.showMessageDialog(ventana, "Eliminación cancelada.");
        }
        return;
    }

    public static void registrarVenta(JFrame ventana, ArrayList<Venta> listaVentas, ArrayList<Producto> listaProductos, DefaultTableModel modeloVentas, DefaultTableModel modeloProductos) {
        if (listaVentas.size() >= MAX_VENTAS) {
            JOptionPane.showMessageDialog(ventana, "El registro de ventas está lleno (máximo " + MAX_VENTAS + " ventas).");
        } else {

            Producto producto = null;
            int indiceProducto = -1;
            do {
                String clave = JOptionPane.showInputDialog(ventana, "Ingrese el ID o nombre del producto vendido: ");
                if (clave == null) return;

                clave = clave.trim();
                if (clave.length() == 0) {
                    JOptionPane.showMessageDialog(ventana, "El texto no puede estar vacío.");
                } else if (clave.contains(",")) {
                    JOptionPane.showMessageDialog(ventana, "El texto no puede contener comas.");
                } else {
                    for (int index = 0; index < listaProductos.size(); index++) {
                        Producto p = listaProductos.get(index);
                        if (p.id.equalsIgnoreCase(clave) || p.nombre.equalsIgnoreCase(clave)) {
                            producto = p;
                            indiceProducto = index;
                            break;
                        }
                    }
                    if (producto == null) {
                        JOptionPane.showMessageDialog(ventana, "No se encontró un producto con el ID o nombre proporcionado.");
                    }
                }
            } while (producto == null);

            int unidades;
            do {
                String entrada = JOptionPane.showInputDialog(ventana, "Ingrese las unidades vendidas: ");
                if (entrada == null) return;
                try {
                    unidades = Integer.parseInt(entrada.trim());
                    if (unidades <= 0) {
                        JOptionPane.showMessageDialog(ventana, "El número de unidades debe ser mayor que cero.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(ventana, "Por favor, ingrese un número válido para las unidades.");
                    unidades = -1;
                }

            } while (unidades <= 0);

            if (unidades > producto.inventarioActual) {
                JOptionPane.showMessageDialog(ventana, "Inventario insuficiente. Disponible: " + producto.inventarioActual);
            } else {
                LocalDate hoy = LocalDate.now();
                String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
                int numeroDia = hoy.getDayOfWeek().getValue(); // 1 = lunes ... 7 = domingo
                String nombreDia = dias[numeroDia - 1]; // los arreglos empiezan en 0, por eso se resta 1 al número del día
                String fecha = hoy.toString(); // toString() convierte la fecha a texto (AAAA-MM-DD)
                String idVenta = "VENT-" + (listaVentas.size() + 1);

                Venta venta = crearVenta(idVenta, fecha, nombreDia, producto.categoria, producto.nombre, unidades, producto.precioVenta, producto.costo);
                listaVentas.add(venta);

                producto.inventarioActual = producto.inventarioActual - unidades;
                modeloProductos.setValueAt(producto.inventarioActual, indiceProducto, 5);

                double ingreso = venta.calcularIngreso();
                double ganancia = venta.calcularGanancia();
                JOptionPane.showMessageDialog(ventana, "Venta registrada: " + idVenta
                    + "\nFecha: " + fecha + " (" + nombreDia + ")"
                    + "\nProducto: " + producto.nombre + " x" + unidades
                    + "\nIngreso: $" + ingreso + "\nGanancia: $" + ganancia
                    + "\nInventario restante: " + producto.inventarioActual);
                Object[] fila = {idVenta, fecha, nombreDia, producto.categoria, producto.nombre, unidades, producto.precioVenta, producto.costo, ingreso};
                modeloVentas.addRow(fila); // agrega la venta a la tabla de ventas
            }

        }
    }

    public static void modificarProducto(JFrame ventana, ArrayList<Producto> listaProductos, DefaultTableModel modeloProductos) {

        Producto producto = null;
        int indice = -1;
        do {
            String idAModificar = JOptionPane.showInputDialog(ventana, "Ingrese el ID o nombre del producto a modificar: ");
            if (idAModificar == null) return;

            idAModificar = idAModificar.trim();
            if (idAModificar.length() == 0) {
                JOptionPane.showMessageDialog(ventana, "El texto no puede estar vacío.");
            } else if (idAModificar.contains(",")) {
                JOptionPane.showMessageDialog(ventana, "El texto no puede contener comas.");
            } else {
                for (int i = 0; i < listaProductos.size(); i++) {
                    Producto p = listaProductos.get(i);
                    if (p.id.equalsIgnoreCase(idAModificar) || p.nombre.equalsIgnoreCase(idAModificar)) {
                        producto = p;
                        indice = i;
                        break; // Salir del bucle si se encuentra el producto
                    }
                }
                if (producto == null) {
                    JOptionPane.showMessageDialog(ventana, "No se encontró un producto con el ID o nombre proporcionado.");
                }
            }
        } while (producto == null);

        String[] opciones = {"Nombre", "Categoría", "Precio de venta", "Costo", "Inventario actual", "Límite de inventario"};
        int seleccion;

        do {
            String info = "Producto: " + producto.id + " | " + producto.nombre + " (" + producto.categoria + ")\n"
                        + "Precio: $" + producto.precioVenta + " | Costo: $" + producto.costo + "\n"
                        + "Inventario: " + producto.inventarioActual + " | Límite: " + producto.limiteInventario + "\n"
                        + "¿Qué desea modificar?";
            seleccion = JOptionPane.showOptionDialog(ventana, info, "Modificar Producto", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

            if (seleccion == 0) { // Modificar nombre
                String nuevoNombre;
                boolean nombreOk;
                do {
                    nombreOk = false;
                    nuevoNombre = JOptionPane.showInputDialog(ventana, "Ingrese el nuevo nombre del producto: ");
                    if (nuevoNombre == null) break; // Permitir cancelar y regresar al menú de opciones
                    nuevoNombre = nuevoNombre.trim();
                    if (nuevoNombre.isEmpty()) {
                        JOptionPane.showMessageDialog(ventana, "El nombre no puede estar vacío.");
                    } else if (nuevoNombre.contains(",")) {
                        JOptionPane.showMessageDialog(ventana, "El nombre no puede contener comas.");
                    } else {
                        producto.nombre = nuevoNombre;
                        modeloProductos.setValueAt(producto.nombre, indice, 2); // Actualizar tabla
                        nombreOk = true;
                    }
                } while (!nombreOk);

            } else if (seleccion == 1) { // Modificar categoría
                String nuevaCategoria;
                boolean categoriaOk;
               
                do {
                   categoriaOk = false;
                   nuevaCategoria = JOptionPane.showInputDialog(ventana, "Ingrese la nueva categoría (Lácteos, Embutidos, Abarrotes, Bebidas): ");
                   if (nuevaCategoria == null) break; // Permitir cancelar y regresar al menú de opciones
                   nuevaCategoria = nuevaCategoria.trim();

                    if (nuevaCategoria.length() == 0) { 
                        JOptionPane.showMessageDialog(ventana, "El texto no puede estar vacío.");
                    } else if (nuevaCategoria.contains(",")) {
                        JOptionPane.showMessageDialog(ventana, "El texto no puede contener comas.");
                    } else if (categoriaValida(nuevaCategoria)) {
                        producto.categoria = nuevaCategoria;
                        modeloProductos.setValueAt(producto.categoria, indice, 1); // Actualizar tabla
                        categoriaOk = true;
                    } else {
                        JOptionPane.showMessageDialog(ventana, "La categoría debe ser Lácteos, Embutidos, Abarrotes o Bebidas.");
                        
                    } 
                } while (!categoriaOk);
                
            } else if (seleccion == 2) { // Modificar precio de venta
                double nuevoPrecio;
                do {
                    String entrada = JOptionPane.showInputDialog(ventana, "Ingrese el nuevo precio de venta: ");
                    if (entrada == null) break;
                    try {
                        nuevoPrecio = Double.parseDouble(entrada.trim());
                        if (nuevoPrecio < 0) {
                            JOptionPane.showMessageDialog(ventana, "El precio no puede ser negativo.");
                        }else {
                            producto.precioVenta = nuevoPrecio;
                            modeloProductos.setValueAt(producto.precioVenta, indice, 3); // Actualizar tabla
                        }
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(ventana, "Precio inválido.");
                        nuevoPrecio = -1; // Para que entre en el while
                    }
                } while (nuevoPrecio < 0);
                
            } else if (seleccion == 3) { // Modificar costo
                double nuevoCosto;
                do {
                    String entrada = JOptionPane.showInputDialog(ventana, "Ingrese el nuevo costo: ");
                    if (entrada == null) break;
                    try {
                        nuevoCosto = Double.parseDouble(entrada.trim());
                        if (nuevoCosto < 0) {
                            JOptionPane.showMessageDialog(ventana, "El costo no puede ser negativo.");
                        } else {
                            producto.costo = nuevoCosto;
                            modeloProductos.setValueAt(producto.costo, indice, 4); 
                        }
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(ventana, "Costo inválido.");
                        nuevoCosto = -1; 
                    }
                } while (nuevoCosto < 0);
                
            } else if (seleccion == 4) { // Modificar inventario actual
                int nuevoInventario;
                do {
                    String entrada = JOptionPane.showInputDialog(ventana, "Ingrese el nuevo inventario actual: ");
                    if (entrada == null) break;
                    try {
                        nuevoInventario = Integer.parseInt(entrada.trim());
                        if (nuevoInventario < 0) {
                            JOptionPane.showMessageDialog(ventana, "El inventario no puede ser negativo.");
                        } else {
                            producto.inventarioActual = nuevoInventario;
                            modeloProductos.setValueAt(producto.inventarioActual, indice, 5); 
                        }
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(ventana, "Inventario inválido.");
                        nuevoInventario = -1; 
                    }
                } while (nuevoInventario < 0);
                
            } else if (seleccion == 5) { // Modificar límite de inventario
                int nuevoLimite;
                do {
                    String entrada = JOptionPane.showInputDialog(ventana, "Ingrese el nuevo límite de inventario: ");
                    if (entrada == null) break;
                    try {
                        nuevoLimite = Integer.parseInt(entrada.trim());
                        if (nuevoLimite < 0) {
                            JOptionPane.showMessageDialog(ventana, "El límite de inventario no puede ser negativo.");
                        } else {
                            producto.limiteInventario = nuevoLimite;
                            modeloProductos.setValueAt(producto.limiteInventario, indice, 6); 
                        }
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(ventana, "Límite de inventario inválido.");
                        nuevoLimite = -1; 
                    }
                } while (nuevoLimite < 0);

            } 
        } while (seleccion != JOptionPane.CLOSED_OPTION);
    }
    public static void calcularIndicadores(JFrame ventana, ArrayList<Producto> listaProductos, ArrayList<Venta> listaVentas) {
        int totalUnidades = 0;
        double ingresosBrutos = 0;
        double gananciaAcumulada = 0;
        
        for (int i = 0; i < listaVentas.size(); i++) {
            Venta v = listaVentas.get(i);
            totalUnidades += v.unidades;
            ingresosBrutos += v.calcularIngreso();
            gananciaAcumulada += v.calcularGanancia();
        }

        int productosSuficientes = 0;
        for (int i = 0; i < listaProductos.size(); i++) {
            Producto p = listaProductos.get(i);
            if (!p.necesitaReabastecimiento()) {
                productosSuficientes += 1;
            }
        }

        int cobertura = 0;
        if (listaProductos.size() > 0) { 
            cobertura = productosSuficientes * 100 / listaProductos.size();
        }

        for (int i = 0; i < listaProductos.size(); i++) {
            Producto p = listaProductos.get(i);
            int unidadesProducto = 0;
            for (int j = 0; j < listaVentas.size(); j++) {
                Venta v = listaVentas.get(j);
                if (v.producto.equals(p.nombre)) {
                    unidadesProducto += v.unidades;
                }
            }
            double gananciaProducto = unidadesProducto * p.calcularGananciaUnitaria();
            JOptionPane.showMessageDialog(ventana, "Producto: " + p.nombre + "\nUnidades vendidas: " + unidadesProducto + "\nGanancia: $" + gananciaProducto);
        }
        JOptionPane.showMessageDialog(ventana, "Total de unidades vendidas: " + totalUnidades + "\nIngresos brutos: $" + ingresosBrutos + "\nGanancia acumulada: $" + gananciaAcumulada + "\nCobertura de inventario: " + cobertura + "%");
        
    }
   
    public static void evaluarReabastecimiento(JFrame ventana, ArrayList<Producto> listaProductos) {
        ArrayList<Producto> productosCriticos = new ArrayList<>();

        for (int i = 0; i < listaProductos.size(); i++) {
            Producto p = listaProductos.get(i);
            if (p.necesitaReabastecimiento()) {
                productosCriticos.add(p);
            }
        }

        if (productosCriticos.size() == 0) {
            JOptionPane.showMessageDialog(ventana, "Stock correcto: ningún producto alcanzó su nivel crítico.");
        } else {
            JOptionPane.showMessageDialog(ventana, "ALERTA: " + productosCriticos.size() + " producto(s) en nivel crítico. Sugerencias de compra:");
            for (int i = 0; i < productosCriticos.size(); i++) {
                Producto p = productosCriticos.get(i);
                JOptionPane.showMessageDialog(ventana, "Producto: " + p.nombre + "\nCategoría: " + p.categoria + "\nInventario actual: " + p.inventarioActual + "\nLímite de inventario: " + p.limiteInventario);
            }
        }
        JOptionPane.showMessageDialog(ventana, "Productos con stock correcto: " + (listaProductos.size() - productosCriticos.size()) + " de " + listaProductos.size());
    }

    public static void generarGraficas(JFrame ventana, ArrayList<Producto> listaProductos, ArrayList<Venta> listaVentas) {
        String[] opciones = {"Gráfica de Ingresos", "Gráfica de Inventario"};
        int seleccion;
        do {
            seleccion = JOptionPane.showOptionDialog(ventana, "Seleccione la característica para generar la gráfica:", "Característica de la Gráfica", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
            if (seleccion == 0) {
                generarGraficaIngreso(listaVentas);
                break;
            } else if (seleccion == 1) {
                generarGraficaInventario(listaProductos);
                break;
            } 
        } while (seleccion != JOptionPane.CLOSED_OPTION);    
    }   

    public static void guardarCSVySalir(JFrame ventana, ArrayList<Producto> listaProductos, ArrayList<Venta> listaVentas) {
        boolean productosGuardados = false;
        boolean ventasGuardadas = false;
        try {
            JFileChooser selectorProd = new JFileChooser();
            selectorProd.setDialogTitle("Guardar CSV de Productos");
            selectorProd.setSelectedFile(new File("productos_actualizado.csv"));
            if (selectorProd.showSaveDialog(ventana) == JFileChooser.APPROVE_OPTION) {
                PrintWriter escritorProd = new PrintWriter(selectorProd.getSelectedFile(), "UTF-8");
                escritorProd.println("ID,Categoria,Nombre,Precio,Costo,Inventario,Limite");
                for (int i = 0; i < listaProductos.size(); i++) {
                    Producto p = listaProductos.get(i);
                    escritorProd.println(p.id + "," + p.categoria + "," + p.nombre + "," + p.precioVenta + "," + p.costo + "," + p.inventarioActual + "," + p.limiteInventario);
                }
                escritorProd.close();
                productosGuardados = true;
            }

            JFileChooser selectorVentas = new JFileChooser();
            selectorVentas.setDialogTitle("Guardar CSV de Ventas");
            selectorVentas.setSelectedFile(new File("ventas_actualizado.csv"));
            if (selectorVentas.showSaveDialog(ventana) == JFileChooser.APPROVE_OPTION) {
                PrintWriter escritorVentas = new PrintWriter(selectorVentas.getSelectedFile(), "UTF-8");
                escritorVentas.println("ID,Fecha,Dia,Categoria,Producto,Unidades,Precio,Costo");
                for (int i = 0; i < listaVentas.size(); i++) {
                    Venta v = listaVentas.get(i);
                    escritorVentas.println(v.id + "," + v.fecha + "," + v.diaSemana + "," + v.categoria + "," + v.producto + "," + v.unidades + "," + v.precioVenta + "," + v.costoVenta);
                }
                escritorVentas.close();
                ventasGuardadas = true;
            }
            if (productosGuardados && ventasGuardadas) {
                JOptionPane.showMessageDialog(ventana, "Datos guardados correctamente. Saliendo de la aplicación.");
                System.exit(0);
            }
            JOptionPane.showMessageDialog(ventana, "No se guardaron los dos archivos, por eso el sistema no se cerrará.");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(ventana, "Error al guardar los archivos CSV: " + e.getMessage());
        }
    
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Cremería Hermanos Coronel - Catálogo");
            ArrayList<Producto> listaProductos = new ArrayList<>();
            ArrayList<Venta> listaVentas = new ArrayList<>();

            String[] columnasProductos = {"ID", "Categoría", "Nombre", "Precio (MXN)", "Costo (MXN)", "Inventario", "Límite"};
            DefaultTableModel modeloProductos = new DefaultTableModel(columnasProductos, 0);
            String[] columnasVentas = {"ID", "Fecha", "Día", "Categoría", "Producto", "Unidades", "Precio (MXN)", "Costo (MXN)", "Ingreso"};
            DefaultTableModel modeloVentas = new DefaultTableModel(columnasVentas, 0);

            // BARRA DE MENÚ
            JMenuBar barraMenu = new JMenuBar();
            JMenu menuArchivo = new JMenu("Archivo");
            JMenu menuGestion = new JMenu("Gestión");
            JMenu menuReportes = new JMenu("Análisis y Reportes");

            JMenuItem itemGuardarSalir = new JMenuItem("Guardar CSV y Salir");

            JMenuItem itemAgregar = new JMenuItem("1. Agregar Producto");
            JMenuItem itemEliminar = new JMenuItem("2. Eliminar Producto");
            JMenuItem itemRegistrarVenta = new JMenuItem("3. Registrar Venta");
            JMenuItem itemModificarProducto = new JMenuItem("4. Modificar Producto");

            JMenuItem itemIndicadores = new JMenuItem("5. Calcular Indicadores");
            JMenuItem itemReabastecimiento = new JMenuItem("6. Evaluación de Reabastecimiento");
            JMenuItem itemGraficas = new JMenuItem("7. Generar Gráficas");


            // Arreglo para controlar todas las opciones que dependen de tener ambos CSV cargados
            JMenuItem[] opcionesBloqueadas = {
                itemAgregar, itemEliminar, itemRegistrarVenta, itemModificarProducto,
                itemIndicadores, itemReabastecimiento, itemGraficas, itemGuardarSalir
            };

            // Iniciar todas las opciones deshabilitadas hasta cargar Productos y Ventas
            for (int i = 0; i < opcionesBloqueadas.length; i++) {
                opcionesBloqueadas[i].setEnabled(false);
            }

            itemAgregar.addActionListener(e -> {
                JOptionPane.showMessageDialog(ventana, "Opción seleccionada: Agregar Producto");
                agregarProducto(ventana, listaProductos, modeloProductos);
            });
            itemEliminar.addActionListener(e -> {
                JOptionPane.showMessageDialog(ventana, "Opción seleccionada: Eliminar Producto");
                eliminarProducto(ventana, listaProductos, modeloProductos);
            });
            itemRegistrarVenta.addActionListener(e -> {
                JOptionPane.showMessageDialog(ventana, "Opción seleccionada: Registrar Venta");
                registrarVenta(ventana, listaVentas, listaProductos, modeloVentas, modeloProductos);
            });
            itemModificarProducto.addActionListener(e -> {
                JOptionPane.showMessageDialog(ventana, "Opción seleccionada: Modificar Producto");
                modificarProducto(ventana, listaProductos, modeloProductos);
            });
            itemIndicadores.addActionListener(e -> {
                JOptionPane.showMessageDialog(ventana, "Opción seleccionada: Calcular Indicadores");
                calcularIndicadores(ventana, listaProductos, listaVentas);
            });
            itemReabastecimiento.addActionListener(e -> {
                JOptionPane.showMessageDialog(ventana, "Opción seleccionada: Evaluación de Reabastecimiento");
                evaluarReabastecimiento(ventana, listaProductos);
            });
            itemGraficas.addActionListener(e -> {
                JOptionPane.showMessageDialog(ventana, "Opción seleccionada: Generar Gráficas");
                generarGraficas(ventana, listaProductos, listaVentas);
            });
            itemGuardarSalir.addActionListener(e -> {
                JOptionPane.showMessageDialog(ventana, "Opción seleccionada: Guardar CSV y Salir");
                guardarCSVySalir(ventana, listaProductos, listaVentas);
            });

            menuArchivo.add(itemGuardarSalir);

            menuGestion.add(itemAgregar);
            menuGestion.add(itemEliminar);
            menuGestion.add(itemRegistrarVenta);
            menuGestion.add(itemModificarProducto);

            menuReportes.add(itemIndicadores);
            menuReportes.add(itemReabastecimiento);
            menuReportes.add(itemGraficas);

            barraMenu.add(menuArchivo);
            barraMenu.add(menuGestion);
            barraMenu.add(menuReportes);
            ventana.setJMenuBar(barraMenu);

            // PESTAÑA DE PRODUCTOS
            JTable tablaProductos = new JTable(modeloProductos);
            JButton botonAbrirProductos = new JButton("Abrir CSV de productos");
            botonAbrirProductos.addActionListener(e -> {
                JFileChooser selector = new JFileChooser();
                int respuesta = selector.showOpenDialog(ventana);
                if (respuesta == JFileChooser.APPROVE_OPTION) {
                    File archivo = selector.getSelectedFile();
                    listaProductos.clear();
                    cargarProductosCSV(archivo, listaProductos);
                    llenarTablaProductos(modeloProductos, listaProductos);

                    // Habilitar el menú solo si ya se cargaron tanto productos como ventas
                    boolean datosListos = !listaProductos.isEmpty() && !listaVentas.isEmpty();
                    for (int i = 0; i < opcionesBloqueadas.length; i++) {
                        opcionesBloqueadas[i].setEnabled(datosListos);
                    }
                    if (datosListos) {
                        JOptionPane.showMessageDialog(ventana, "Ambos archivos cargados. Menú de operaciones habilitado.");
                    }
                }
            });
            JPanel panelProductos = new JPanel(new BorderLayout()); // JPanel: contenedor que agrupa el botón y la tabla de una pestaña
            panelProductos.add(botonAbrirProductos, BorderLayout.NORTH);
            panelProductos.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

            // PESTAÑA DE VENTAS
            JTable tablaVentas = new JTable(modeloVentas);
            JButton botonAbrirVentas = new JButton("Abrir CSV de ventas ...");
            botonAbrirVentas.addActionListener(e -> {
                JFileChooser selector = new JFileChooser();
                int respuesta = selector.showOpenDialog(ventana);
                if (respuesta == JFileChooser.APPROVE_OPTION) {
                    File archivo = selector.getSelectedFile();
                    listaVentas.clear();
                    cargarVentasCSV(archivo, listaVentas);
                    llenarTablaVentas(modeloVentas, listaVentas);

                    // Habilitar el menú solo si ya se cargaron tanto productos como ventas
                    boolean datosListos = !listaProductos.isEmpty() && !listaVentas.isEmpty();
                    for (int i = 0; i < opcionesBloqueadas.length; i++) {
                        opcionesBloqueadas[i].setEnabled(datosListos);
                    }
                    if (datosListos) {
                        JOptionPane.showMessageDialog(ventana, "Ambos archivos cargados. Menú de operaciones habilitado.");
                    }
                }
            });
            JPanel panelVentas = new JPanel(new BorderLayout());
            panelVentas.add(botonAbrirVentas, BorderLayout.NORTH);
            panelVentas.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);

            // JTabbedPane: reúne los paneles en pestañas dentro de la misma ventana
            JTabbedPane pestanas = new JTabbedPane();
            pestanas.addTab("Productos", panelProductos);
            pestanas.addTab("Ventas", panelVentas);

            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.add(pestanas, BorderLayout.CENTER); // la ventana muestra las pestañas (Productos y Ventas)
            ventana.setSize(1200, 600);
            ventana.setVisible(true);
        });
    }
}