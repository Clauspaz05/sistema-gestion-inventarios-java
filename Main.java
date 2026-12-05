Main.java.


import java.util.ArrayList;
import java.util.List;

/**
 * Interfaz que define el contrato de gestion de inventario para los productos.
 * Obliga a las clases que la implementen a definir como se verifica su disponibilidad
 * y como se les aplica un descuento.
 */
interface Inventariable {
    boolean estaDisponible();
    double calcularPrecioConDescuento(double porcentajeDescuento);
}

/**
 * Clase abstracta Producto: representa las caracteristicas y comportamientos comunes
 * a todos los articulos del inventario, pero no puede instanciarse directamente.
 */
abstract class Producto implements Inventariable {
    // Atributos comunes protegidos para que las subclases puedan acceder a ellos
    protected String codigo;
    protected String nombre;
    protected double precioBase;
    protected int stock;

    // Constructor de la clase base
    public Producto(String codigo, String nombre, double precioBase, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.stock = stock;
    }

    // Metodo abstracto: cada subclase definira su propia regla de calculo de precio final
    public abstract double calcularPrecioFinal();

    // Metodo abstracto: cada subclase mostrara detalles especificos de su categoria
    public abstract String obtenerDetalleCategoria();

    // Implementacion comun de la interfaz Inventariable
    @Override
    public boolean estaDisponible() {
        return this.stock > 0;
    }

    // Implementacion base de descuento sobre el precio base
    @Override
    public double calcularPrecioConDescuento(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            return this.precioBase;
        }
        return this.precioBase - (this.precioBase * (porcentajeDescuento / 100.0));
    }

    // Metodo concreto comun para resumir el estado del producto
    public String resumenBasico() {
        return "[" + codigo + "] " + nombre + " | Stock: " + stock +
               " | Disponible: " + (estaDisponible() ? "Si" : "No");
    }
}

/**
 * Subclase Electronico: hereda de Producto e implementa reglas propias de electronica
 * (por ejemplo, un recargo adicional por garantia extendida o impuesto especial).
 */
class Electronico extends Producto {
    private int mesesGarantia;

    public Electronico(String codigo, String nombre, double precioBase, int stock, int mesesGarantia) {
        super(codigo, nombre, precioBase, stock);
        this.mesesGarantia = mesesGarantia;
    }

    @Override
    public double calcularPrecioFinal() {
        // Ejemplo: se suma un 10% por soporte y garantia de fabrica
        return precioBase * 1.10;
    }

    @Override
    public String obtenerDetalleCategoria() {
        return "Categoria: Electronico | Garantia: " + mesesGarantia + " meses";
    }
}

/**
 * Subclase Alimento: hereda de Producto y aplica un descuento automatico si esta
 * proximo a caducar (por ejemplo, menos de 5 dias restantes).
 */
class Alimento extends Producto {
    private int diasParaCaducar;

    public Alimento(String codigo, String nombre, double precioBase, int stock, int diasParaCaducar) {
        super(codigo, nombre, precioBase, stock);
        this.diasParaCaducar = diasParaCaducar;
    }

    @Override
    public double calcularPrecioFinal() {
        // Polimorfismo: si caduca en 5 dias o menos, aplica 25% de descuento automatico
        if (diasParaCaducar <= 5) {
            return calcularPrecioConDescuento(25.0);
        }
        return precioBase;
    }

    @Override
    public String obtenerDetalleCategoria() {
        return "Categoria: Alimento | Dias para caducar: " + diasParaCaducar;
    }
}

/**
 * Subclase Ropa: hereda de Producto y maneja talla y temporada.
 */
class Ropa extends Producto {
    private String talla;
    private String temporada;

    public Ropa(String codigo, String nombre, double precioBase, int stock, String talla, String temporada) {
        super(codigo, nombre, precioBase, stock);
        this.talla = talla;
        this.temporada = temporada;
    }

    @Override
    public double calcularPrecioFinal() {
        // Ejemplo: si es temporada de liquidacion/invierno, aplica 15% de ajuste promocional
        if (temporada.equalsIgnoreCase("Invierno")) {
            return calcularPrecioConDescuento(15.0);
        }
        return precioBase;
    }

    @Override
    public String obtenerDetalleCategoria() {
        return "Categoria: Ropa | Talla: " + talla + " | Temporada: " + temporada;
    }
}

/**
 * Clase principal: instancia objetos de distintas subclases y demuestra el polimorfismo
 * tratandolos de forma uniforme mediante una lista de tipo Producto.
 */
public class Main {
    public static void main(String[] args) {
        // Lista polimorfica: almacena referencias de tipo Producto apuntando a distintas subclases
        List<Producto> inventario = new ArrayList<>();

        // Instanciacion de objetos de cada subclase
        inventario.add(new Electronico("ELE-01", "Audifonos Inalambricos", 1200.0, 8, 12));
        inventario.add(new Alimento("ALI-02", "Leche Fresca 1L", 28.0, 15, 3));
        inventario.add(new Ropa("ROP-03", "Chaqueta Termica", 950.0, 0, "M", "Invierno"));
        inventario.add(new Alimento("ALI-04", "Arroz Integral 1kg", 35.0, 20, 120));

        System.out.println("=== REPORTE DE INVENTARIO (DEMOSTRACION DE POLIMORFISMO) ===\n");

        double valorTotalInventario = 0.0;

        // Recorremos la coleccion llamando a los mismos metodos en cada objeto
        for (Producto p : inventario) {
            System.out.println(p.resumenBasico());
            System.out.println("  " + p.obtenerDetalleCategoria());
            System.out.printf("  Precio base: $%.2f | Precio final (polimorfico): $%.2f%n",
                              p.precioBase, p.calcularPrecioFinal());

            if (p.estaDisponible()) {
                valorTotalInventario += p.calcularPrecioFinal() * p.stock;
            } else {
                System.out.println("  Aviso: Producto sin stock disponible para venta.");
            }
            System.out.println("-----------------------------------------------------------");
        }

        System.out.printf("Valor total estimado del inventario disponible: $%.2f%n", valorTotalInventario);
    }
}
