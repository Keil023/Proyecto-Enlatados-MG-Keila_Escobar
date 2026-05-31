package com.enlatadosmg.service;

import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.entity.Repartidor;
import com.enlatadosmg.entity.Usuario;
import com.enlatadosmg.entity.Vehiculo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class CargadorCsvService {

    private static final String SEPARADOR = ";";

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private RepartidorService repartidorService;

    @Autowired
    private VehiculoService vehiculoService;

    // clase para guardar cuantos registros salieron bien, cuantos se omitieron y cuantos fallaron
    public static final class ResultadoCarga {

        private int exitosos = 0;
        private int omitidos = 0;
        private int errores  = 0;
        private final List<String> bitacora = new ArrayList<>();

        void registrarExito() {
            exitosos++;
        }

        void registrarOmitido(String mensaje) {
            omitidos++;
            bitacora.add("[OMITIDO] " + mensaje);
        }

        void registrarError(String mensaje) {
            errores++;
            bitacora.add("[ERROR]   " + mensaje);
        }

        public int getExitosos() {
            return exitosos;
        }

        public int getOmitidos() {
            return omitidos;
        }

        public int getErrores() {
            return errores;
        }

        public List<String> getBitacora() {
            return Collections.unmodifiableList(bitacora);
        }

        public boolean tieneProblemas() {
            return !bitacora.isEmpty();
        }
    }

    @FunctionalInterface
    private interface ProcesadorLinea {
        void procesar(String[] campos)
                throws IllegalArgumentException, NumberFormatException;
    }

    public ResultadoCarga cargarUsuarios(InputStream flujo) {
        return procesarCsv(flujo, 4, campos ->
                usuarioService.registrar(
                        campos[0], campos[1], campos[2], campos[3]));
    }

    public ResultadoCarga cargarClientes(InputStream flujo) {
        return procesarCsv(flujo, 5, campos ->
                clienteService.registrar(
                        campos[0], campos[1], campos[2], campos[3], campos[4]));
    }

    public ResultadoCarga cargarRepartidores(InputStream flujo) {
        return procesarCsv(flujo, 5, campos ->
                repartidorService.registrar(
                        campos[0], campos[1], campos[2], campos[3], campos[4]));
    }

    public ResultadoCarga cargarVehiculos(InputStream flujo) {
        return procesarCsv(flujo, 6, campos -> {
            // si el anio no es numero se registra como error de formato
            int anio = Integer.parseInt(campos[4]);
            vehiculoService.registrar(
                    campos[0], campos[1], campos[2], campos[3], anio, campos[5]);
        });
    }

    // lee el archivo linea por linea y procesa cada registro
    private ResultadoCarga procesarCsv(InputStream flujo,
                                        int columnasMinimas,
                                        ProcesadorLinea procesador) {
        ResultadoCarga resultado = new ResultadoCarga();
        int numeroLinea = 0;

        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(flujo, StandardCharsets.UTF_8))) {

            String linea;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();

                // saltar lineas vacias y comentarios
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }

                // separar por punto y coma
                String[] campos = linea.split(SEPARADOR, -1);
                for (int i = 0; i < campos.length; i++) {
                    campos[i] = campos[i].trim();
                }

                // revisar que tenga suficientes columnas
                if (campos.length < columnasMinimas) {
                    resultado.registrarError(
                            "Linea " + numeroLinea
                            + ": se esperaban al menos " + columnasMinimas
                            + " columnas, se encontraron " + campos.length
                            + " — \"" + linea + "\"");
                    continue;
                }

                try {
                    procesador.procesar(campos);
                    resultado.registrarExito();

                } catch (NumberFormatException excepcion) {
                    // campo numerico invalido
                    resultado.registrarError(
                            "Linea " + numeroLinea
                            + ": valor numerico invalido — " + excepcion.getMessage()
                            + " en \"" + linea + "\"");

                } catch (IllegalArgumentException excepcion) {
                    // registro descartado: duplicado o datos invalidos (ej. licencia mala)
                    System.out.println("Registro descartado: " + excepcion.getMessage());
                    resultado.registrarOmitido(
                            "Linea " + numeroLinea + ": " + excepcion.getMessage());

                } catch (Exception excepcion) {
                    resultado.registrarError(
                            "Linea " + numeroLinea + ": " + excepcion.getMessage());
                }
            }

        } catch (IOException excepcion) {
            resultado.registrarError(
                    "No se pudo leer el archivo: " + excepcion.getMessage());
        }

        return resultado;
    }
}
