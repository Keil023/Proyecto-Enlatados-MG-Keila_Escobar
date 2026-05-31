package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.GeneradorReporte;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import com.enlatadosmg.view.componentes.MainLayout;

@Route(value = "reportes", layout = MainLayout.class)
@PageTitle("Reportes | Enlatados MG")
public class ReporteView extends VerticalLayout {

    private final GeneradorReporte generadorReporte;

    public ReporteView(GeneradorReporte generadorReporte) {
        this.generadorReporte = generadorReporte;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(construirEncabezado());
        add(construirPanelBotones());
    }

    private VerticalLayout construirEncabezado() {
        H2 titulo = new H2("Reportes de Estructuras de Datos");
        Span subtitulo = new Span(
                "Selecciona una estructura para generar su grafo en tiempo real — Enlatados MG");
        VerticalLayout encabezado = new VerticalLayout(titulo, subtitulo);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        return encabezado;
    }

    private FlexLayout construirPanelBotones() {
        FlexLayout panel = new FlexLayout();
        panel.getStyle()
                .set("flex-wrap", "wrap")
                .set("gap", "1rem")
                .set("padding-top", "0.5rem");

        panel.add(crearBoton("Reporte Usuarios (Lista)",    VaadinIcon.USER,    "usuarios"));
        panel.add(crearBoton("Reporte Clientes (AVL)",      VaadinIcon.CONNECT, "clientes"));
        panel.add(crearBoton("Reporte Repartidores (Cola)", VaadinIcon.CAR,     "repartidores"));
        panel.add(crearBoton("Reporte Vehiculos (Cola)",    VaadinIcon.TRUCK,   "vehiculos"));
        panel.add(crearBoton("Reporte Almacen (Pila)",      VaadinIcon.STORAGE, "almacen"));

        return panel;
    }

    private Button crearBoton(String etiqueta, VaadinIcon icono, String clave) {
        Button boton = new Button(etiqueta, icono.create());
        boton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        boton.addClickListener(e -> generarYMostrar(etiqueta, clave));
        return boton;
    }

    private void generarYMostrar(String titulo, String clave) {
        String dot;
        try {
            dot = obtenerDot(clave);
        } catch (IllegalStateException ex) {
            mostrarAviso(ex.getMessage());
            return;
        }

        byte[] png;
        try {
            png = ejecutarGraphviz(dot);
        } catch (IOException ex) {
            mostrarError("Graphviz no esta disponible. "
                    + "Instalalo con: sudo apt install graphviz");
            return;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            mostrarError("La operacion fue interrumpida.");
            return;
        }

        abrirDialogo(titulo, png);
    }

    private String obtenerDot(String clave) {
        return switch (clave) {
            case "usuarios"     -> generadorReporte.generarDotUsuarios();
            case "clientes"     -> generadorReporte.generarDotClientes();
            case "repartidores" -> generadorReporte.generarDotRepartidores();
            case "vehiculos"    -> generadorReporte.generarDotVehiculos();
            case "almacen"      -> generadorReporte.generarDotAlmacen();
            default             -> throw new IllegalArgumentException("Clave desconocida: " + clave);
        };
    }

    // llama a dot -Tpng, escribe el DOT en stdin y lee el PNG desde stdout
    // se usa un hilo aparte para escribir y evitar deadlock en el pipe
    private byte[] ejecutarGraphviz(String dot) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("dot", "-Tpng");
        Process proceso = pb.start();

        byte[] dotBytes = dot.getBytes(StandardCharsets.UTF_8);
        Thread escritor = new Thread(() -> {
            try (OutputStream stdin = proceso.getOutputStream()) {
                stdin.write(dotBytes);
            } catch (IOException ex) {
                // el proceso puede terminar antes de leer todo el input, no es error
            }
        });
        escritor.start();

        byte[] png;
        try (InputStream stdout = proceso.getInputStream()) {
            png = stdout.readAllBytes();
        }

        escritor.join(5_000);
        int codigoSalida = proceso.waitFor();

        if (png.length == 0) {
            throw new IOException("dot termino con codigo " + codigoSalida + " sin generar PNG");
        }
        return png;
    }

    private void abrirDialogo(String titulo, byte[] png) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(titulo);
        dialogo.setWidth("90vw");
        dialogo.setMaxWidth("1200px");
        dialogo.setResizable(true);
        dialogo.setDraggable(true);

        StreamResource recurso = new StreamResource("reporte.png",
                () -> new ByteArrayInputStream(png));

        Image imagen = new Image(recurso, titulo);
        imagen.setMaxWidth("100%");
        imagen.getStyle()
                .set("max-height", "75vh")
                .set("display", "block")
                .set("margin", "auto");

        VerticalLayout contenido = new VerticalLayout(imagen);
        contenido.setAlignItems(Alignment.CENTER);
        contenido.setPadding(false);
        contenido.setSpacing(false);

        Button botonCerrar = new Button("Cerrar", VaadinIcon.CLOSE.create());
        botonCerrar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonCerrar.addClickListener(ev -> dialogo.close());

        dialogo.add(contenido);
        dialogo.getFooter().add(botonCerrar);
        dialogo.open();
    }

    private void mostrarAviso(String mensaje) {
        Notification n = Notification.show(mensaje, 4000,
                Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_WARNING);
    }

    private void mostrarError(String mensaje) {
        Notification n = Notification.show(mensaje, 6000,
                Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
