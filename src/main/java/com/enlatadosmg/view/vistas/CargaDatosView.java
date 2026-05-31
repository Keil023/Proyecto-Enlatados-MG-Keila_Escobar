package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.CargaDatoController;
import com.enlatadosmg.service.CargadorCsvService.ResultadoCarga;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.enlatadosmg.view.componentes.MainLayout;

@Route(value = "carga-datos", layout = MainLayout.class)
@PageTitle("Carga de Datos | Enlatados MG")
public class CargaDatosView extends VerticalLayout {

    private final CargaDatoController cargaDatoController;

    private final MemoryBuffer bufferUsuarios     = new MemoryBuffer();
    private final MemoryBuffer bufferClientes     = new MemoryBuffer();
    private final MemoryBuffer bufferRepartidores = new MemoryBuffer();
    private final MemoryBuffer bufferVehiculos    = new MemoryBuffer();

    private final TextArea textAreaBitacora = new TextArea();

    public CargaDatosView(CargaDatoController cargaDatoController) {
        this.cargaDatoController = cargaDatoController;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(construirEncabezado());
        add(construirFilaUploads());
        add(construirTarjetaAlmacen());
        add(construirPanelBitacora());
    }

    private VerticalLayout construirEncabezado() {
        H2 titulo = new H2("Carga Masiva de Datos");
        Span descripcion = new Span(
                "Suba archivos CSV delimitados por punto y coma (;) "
                + "para inicializar las estructuras del sistema. "
                + "Las lineas con errores se omiten sin detener la carga.");

        VerticalLayout encabezado = new VerticalLayout(titulo, descripcion);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        return encabezado;
    }

    private HorizontalLayout construirFilaUploads() {
        HorizontalLayout fila = new HorizontalLayout(
                construirTarjetaUpload(
                        "Usuarios",
                        "ID ; Nombre ; Apellido ; Contrasenia",
                        "Lista Enlazada",
                        bufferUsuarios,
                        flujo -> {
                            ResultadoCarga r = cargaDatoController.cargarUsuarios(flujo);
                            mostrarResultadoCsv("Usuarios", r);
                        }),
                construirTarjetaUpload(
                        "Clientes",
                        "CUI ; Nombre ; Apellido ; Telefono ; Direccion",
                        "Arbol AVL",
                        bufferClientes,
                        flujo -> {
                            ResultadoCarga r = cargaDatoController.cargarClientes(flujo);
                            mostrarResultadoCsv("Clientes", r);
                        }),
                construirTarjetaUpload(
                        "Repartidores",
                        "CUI ; Nombre ; Apellido ; Licencia ; Telefono",
                        "Cola FIFO",
                        bufferRepartidores,
                        flujo -> {
                            ResultadoCarga r = cargaDatoController.cargarRepartidores(flujo);
                            mostrarResultadoCsv("Repartidores", r);
                        }),
                construirTarjetaUpload(
                        "Vehiculos",
                        "Placa ; Marca ; Modelo ; Color ; Anio ; Transmision",
                        "Cola FIFO",
                        bufferVehiculos,
                        flujo -> {
                            ResultadoCarga r = cargaDatoController.cargarVehiculos(flujo);
                            mostrarResultadoCsv("Vehiculos", r);
                        }));

        fila.setWidthFull();
        fila.setSpacing(true);
        fila.getStyle().set("flex-wrap", "wrap");
        return fila;
    }

    private VerticalLayout construirTarjetaUpload(String titulo,
                                                   String formato,
                                                   String estructura,
                                                   MemoryBuffer buffer,
                                                   AccionCarga accionExito) {
        H3 etiquetaTitulo = new H3(titulo);
        etiquetaTitulo.getStyle().set("margin", "0 0 0.25rem 0");

        Span etiquetaEstructura = new Span("→ " + estructura);
        etiquetaEstructura.getStyle()
                .set("font-size",  "0.75rem")
                .set("color",      "var(--lumo-primary-color)")
                .set("font-weight","bold");

        Span etiquetaFormato = new Span("Formato: " + formato);
        etiquetaFormato.getStyle()
                .set("font-size",   "0.75rem")
                .set("color",       "var(--lumo-secondary-text-color)")
                .set("font-family", "monospace")
                .set("word-break",  "break-all");

        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".csv", "text/csv", "text/plain");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024); // 5 MB
        upload.setDropLabel(new Span("Arrastra el CSV aqui"));
        upload.setWidthFull();

        upload.addSucceededListener(evento -> {
            try {
                accionExito.ejecutar(buffer.getInputStream());
            } catch (Exception excepcion) {
                agregarLineaBitacora("[ERROR] " + titulo + ": " + excepcion.getMessage());
            }
            upload.clearFileList();
        });

        upload.addFailedListener(evento ->
                agregarLineaBitacora("[ERROR] " + titulo
                        + ": la subida del archivo fallo — " + evento.getReason().getMessage()));

        VerticalLayout tarjeta = new VerticalLayout(
                etiquetaTitulo, etiquetaEstructura, etiquetaFormato, upload);
        tarjeta.setSpacing(true);
        tarjeta.setPadding(true);
        tarjeta.getStyle()
                .set("border",           "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius",    "var(--lumo-border-radius-m)")
                .set("background-color", "var(--lumo-base-color)")
                .set("min-width",        "220px")
                .set("flex",             "1 1 220px");
        return tarjeta;
    }

    // tarjeta especial para el almacen, no usa CSV sino un campo numerico
    private VerticalLayout construirTarjetaAlmacen() {
        H3 titulo = new H3("Almacen de Cajas");

        Span etiquetaEstructura = new Span("→ Pila LIFO");
        etiquetaEstructura.getStyle()
                .set("font-size",   "0.75rem")
                .set("color",       "var(--lumo-primary-color)")
                .set("font-weight", "bold");

        Span descripcion = new Span(
                "Sin archivo CSV. Ingrese la cantidad de cajas inicial "
                + "para llenar la Pila LIFO del almacen.");
        descripcion.getStyle()
                .set("font-size", "0.85rem")
                .set("color",     "var(--lumo-secondary-text-color)");

        IntegerField campoCajas = new IntegerField("Cantidad de cajas a ingresar");
        campoCajas.setMin(1);
        campoCajas.setMax(10000);
        campoCajas.setValue(50);
        campoCajas.setHelperText("Rango permitido: 1 – 10 000");
        campoCajas.setWidth("220px");

        Button botonLlenar = new Button("Llenar Pila LIFO");
        botonLlenar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonLlenar.addClickListener(evento -> {
            if (campoCajas.getValue() == null || campoCajas.getValue() < 1) {
                campoCajas.setInvalid(true);
                campoCajas.setErrorMessage("Ingrese al menos 1 caja");
                return;
            }
            campoCajas.setInvalid(false);
            try {
                int stockTotal = cargaDatoController.inicializarAlmacen(
                        campoCajas.getValue());
                mostrarExito("Almacen: " + campoCajas.getValue()
                        + " cajas apiladas. Stock total: " + stockTotal);
                agregarLineaBitacora(
                        "[OK] Almacen — " + campoCajas.getValue()
                        + " cajas apiladas en Pila LIFO. Stock total: " + stockTotal);
            } catch (IllegalArgumentException excepcion) {
                mostrarError("Almacen: " + excepcion.getMessage());
            }
        });

        HorizontalLayout controles = new HorizontalLayout(campoCajas, botonLlenar);
        controles.setDefaultVerticalComponentAlignment(Alignment.END);

        VerticalLayout tarjeta = new VerticalLayout(
                titulo, etiquetaEstructura, descripcion, controles);
        tarjeta.setSpacing(true);
        tarjeta.setPadding(true);
        tarjeta.getStyle()
                .set("border",           "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius",    "var(--lumo-border-radius-m)")
                .set("background-color", "var(--lumo-base-color)");
        return tarjeta;
    }

    private VerticalLayout construirPanelBitacora() {
        H3 titulo = new H3("Bitacora de Carga");

        textAreaBitacora.setWidthFull();
        textAreaBitacora.setHeight("200px");
        textAreaBitacora.setReadOnly(true);
        textAreaBitacora.setPlaceholder(
                "Los resultados de cada carga apareceran aqui...");
        textAreaBitacora.getStyle().set("font-family", "monospace");

        Button botonLimpiar = new Button("Limpiar bitacora");
        botonLimpiar.addThemeVariants(ButtonVariant.LUMO_TERTIARY,
                ButtonVariant.LUMO_SMALL);
        botonLimpiar.addClickListener(e -> textAreaBitacora.clear());

        VerticalLayout panel = new VerticalLayout(titulo, textAreaBitacora, botonLimpiar);
        panel.setSpacing(true);
        panel.setPadding(false);
        return panel;
    }

    private void mostrarResultadoCsv(String entidad, ResultadoCarga resultado) {
        String resumen = String.format(
                "[OK] %s — %d exitosos | %d omitidos | %d errores%n",
                entidad,
                resultado.getExitosos(),
                resultado.getOmitidos(),
                resultado.getErrores());
        agregarLineaBitacora(resumen.trim());

        for (String linea : resultado.getBitacora()) {
            agregarLineaBitacora("    " + linea);
        }

        if (resultado.tieneProblemas()) {
            mostrarAviso(entidad + ": " + resultado.getExitosos()
                    + " exitosos, " + (resultado.getOmitidos() + resultado.getErrores())
                    + " con problemas. Ver bitacora.");
        } else {
            mostrarExito(entidad + ": " + resultado.getExitosos()
                    + " registros cargados exitosamente.");
        }
    }

    private void agregarLineaBitacora(String linea) {
        String contenidoActual = textAreaBitacora.getValue();
        String separador = contenidoActual.isEmpty() ? "" : "\n";
        textAreaBitacora.setValue(contenidoActual + separador + linea);
    }

    private void mostrarExito(String mensaje) {
        Notification n = Notification.show(mensaje, 3500,
                Notification.Position.BOTTOM_END);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void mostrarAviso(String mensaje) {
        Notification n = Notification.show(mensaje, 5000,
                Notification.Position.BOTTOM_END);
        n.addThemeVariants(NotificationVariant.LUMO_WARNING);
    }

    private void mostrarError(String mensaje) {
        Notification n = Notification.show(mensaje, 6000,
                Notification.Position.BOTTOM_END);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    @FunctionalInterface
    private interface AccionCarga {
        void ejecutar(java.io.InputStream flujo) throws Exception;
    }
}
