#!/usr/bin/env bash
# =============================================================================
# generar_graficas.sh
# Proyecto: Enlatados MG — Sistema Logistico
# =============================================================================

set -euo pipefail

# -----------------------------------------------------------------------------
# Constantes de configuracion
# -----------------------------------------------------------------------------
readonly SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
readonly MODULO_VAADIN="$SCRIPT_DIR"
readonly CARPETA_REPORTES="$SCRIPT_DIR/reportes_visuales"

# Directorios excluidos de la busqueda de archivos .dot
readonly EXCLUIR_GIT="*/.git/*"
readonly EXCLUIR_TARGET="*/target/*"
readonly EXCLUIR_IDEA="*/.idea/*"

# Codigos de color ANSI
readonly COLOR_OK="\033[1;32m"    # verde negrita
readonly COLOR_ERR="\033[1;31m"   # rojo negrita
readonly COLOR_WARN="\033[1;33m"  # amarillo negrita
readonly COLOR_INFO="\033[1;34m"  # azul negrita
readonly COLOR_RESET="\033[0m"

# -----------------------------------------------------------------------------
# Funciones de utilidad
# -----------------------------------------------------------------------------
imprimir_seccion() {
    echo ""
    echo -e "${COLOR_INFO}=================================================================${COLOR_RESET}"
    echo -e "${COLOR_INFO}  $1${COLOR_RESET}"
    echo -e "${COLOR_INFO}=================================================================${COLOR_RESET}"
}

imprimir_ok() { echo -e "  ${COLOR_OK}[OK]${COLOR_RESET}    $*"; }
imprimir_error() { echo -e "  ${COLOR_ERR}[ERROR]${COLOR_RESET} $*" >&2; }
imprimir_aviso() { echo -e "  ${COLOR_WARN}[AVISO]${COLOR_RESET} $*"; }
imprimir_fallo() { echo -e "  ${COLOR_ERR}[FALLO]${COLOR_RESET} $*" >&2; }

# -----------------------------------------------------------------------------
# Paso 0: Verificar dependencias
# -----------------------------------------------------------------------------
imprimir_seccion "Paso 0: Verificando dependencias"

if ! command -v mvn &>/dev/null; then
    imprimir_error "Apache Maven no encontrado."
    exit 1
fi
imprimir_ok "mvn encontrado: $(mvn --version 2>&1 | head -1)"

if ! command -v dot &>/dev/null; then
    imprimir_error "Graphviz (dot) no encontrado."
    exit 1
fi
imprimir_ok "dot encontrado: $(dot -V 2>&1)"

if [[ ! -d "$MODULO_VAADIN" ]]; then
    imprimir_error "No se encontro el directorio raiz en: $MODULO_VAADIN"
    exit 1
fi
imprimir_ok "Directorio raiz: $MODULO_VAADIN"

# -----------------------------------------------------------------------------
# Paso 1: Compilar y ejecutar pruebas con Maven
# -----------------------------------------------------------------------------
imprimir_seccion "Paso 1: Ejecutando mvn test"

cd "$MODULO_VAADIN"
echo ""

# Desactivamos temporalmente el chequeo estricto de errores para evitar cierres abruptos
set +e
mvn test --batch-mode > log_pruebas.txt 2>&1
set -e

# Imprimir solo el resumen de las pruebas y el resultado final
grep -E "Tests run:|BUILD" log_pruebas.txt || true

if grep -q "BUILD SUCCESS" log_pruebas.txt; then
    echo ""
    imprimir_ok "Compilacion y pruebas unitarias: BUILD SUCCESS"
else
    echo ""
    imprimir_error "mvn test termino con BUILD FAILURE."
    imprimir_error "Revisa el archivo log_pruebas.txt para ver el detalle de los errores."
    rm -f log_pruebas.txt
    exit 1
fi

# Limpieza del log temporal
rm -f log_pruebas.txt

# -----------------------------------------------------------------------------
# Paso 2: Preparar la carpeta de reportes
# -----------------------------------------------------------------------------
imprimir_seccion "Paso 2: Preparando carpeta de reportes visuales"

mkdir -p "$CARPETA_REPORTES"
imprimir_ok "Carpeta lista: $CARPETA_REPORTES"

# -----------------------------------------------------------------------------
# Paso 3: Buscar archivos .dot en el arbol del proyecto
# -----------------------------------------------------------------------------
imprimir_seccion "Paso 3: Buscando archivos .dot en el proyecto"

mapfile -t ARCHIVOS_DOT < <(
    find "$SCRIPT_DIR" \
        -not -path "$EXCLUIR_GIT" \
        -not -path "$EXCLUIR_TARGET" \
        -not -path "$EXCLUIR_IDEA" \
        -name "*.dot" \
        | sort
)

TOTAL_ENCONTRADOS="${#ARCHIVOS_DOT[@]}"

if [[ "$TOTAL_ENCONTRADOS" -eq 0 ]]; then
    imprimir_aviso "No se encontraron archivos .dot en el proyecto."
    echo ""
    echo -e "${COLOR_WARN}No hay imagenes que generar. El script finaliza sin error.${COLOR_RESET}"
    exit 0
fi

echo ""
echo -e "  Archivos .dot encontrados: ${COLOR_INFO}${TOTAL_ENCONTRADOS}${COLOR_RESET}"
echo ""
for archivo in "${ARCHIVOS_DOT[@]}"; do
    echo "    • $(realpath --relative-to="$SCRIPT_DIR" "$archivo")"
done

# -----------------------------------------------------------------------------
# Paso 4: Convertir cada .dot a .png
# -----------------------------------------------------------------------------
imprimir_seccion "Paso 4: Convirtiendo .dot → .png con Graphviz"

CONVERTIDOS=0
FALLIDOS=0
declare -a RUTAS_PNG_GENERADAS=()

for archivo_dot in "${ARCHIVOS_DOT[@]}"; do
    nombre_base="$(basename "$archivo_dot" .dot)"
    archivo_png_tmp="$(dirname "$archivo_dot")/${nombre_base}.png"

    if dot -Tpng "$archivo_dot" -o "$archivo_png_tmp"; then
        CONVERTIDOS=$((CONVERTIDOS + 1))
        RUTAS_PNG_GENERADAS+=("$archivo_png_tmp")
        imprimir_ok "${nombre_base}.dot  →  ${nombre_base}.png"
    else
        FALLIDOS=$((FALLIDOS + 1))
        imprimir_fallo "No se pudo convertir: $archivo_dot"
    fi
done

# -----------------------------------------------------------------------------
# Paso 5: Mover todos los .png a reportes_visuales/
# -----------------------------------------------------------------------------
imprimir_seccion "Paso 5: Moviendo imagenes a reportes_visuales/"

MOVIDOS=0
for ruta_png in "${RUTAS_PNG_GENERADAS[@]}"; do
    nombre_png="$(basename "$ruta_png")"
    destino="$CARPETA_REPORTES/$nombre_png"

    if mv "$ruta_png" "$destino"; then
        MOVIDOS=$((MOVIDOS + 1))
        imprimir_ok "  →  reportes_visuales/$nombre_png"
    else
        imprimir_fallo "No se pudo mover: $ruta_png"
        FALLIDOS=$((FALLIDOS + 1))
    fi
done

# -----------------------------------------------------------------------------
# Resumen final
# -----------------------------------------------------------------------------
imprimir_seccion "Resumen"

echo ""
printf "  %-38s %s\n" "Archivos .dot encontrados:"  "$TOTAL_ENCONTRADOS"
printf "  %-38s %s\n" "Convertidos a .png:"         "$CONVERTIDOS"
printf "  %-38s %s\n" "Movidos a reportes_visuales/:" "$MOVIDOS"
printf "  %-38s %s\n" "Fallidos:"                   "$FALLIDOS"
echo ""
echo -e "  Imagenes disponibles en:"
echo -e "  ${COLOR_INFO}${CARPETA_REPORTES}/${COLOR_RESET}"
echo ""

if [[ "$FALLIDOS" -gt 0 ]]; then
    imprimir_error "Uno o mas pasos fallaron. Revisa los mensajes anteriores."
    echo -e "${COLOR_INFO}=================================================================${COLOR_RESET}"
    exit 1
fi

echo -e "  ${COLOR_OK}Proceso completado exitosamente.${COLOR_RESET}"
echo -e "${COLOR_INFO}=================================================================${COLOR_RESET}"