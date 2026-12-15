//Añadido nuevo para #60: calcula las noches y el total mientras eliges las fechas
const formReserva = document.getElementById("form-reserva");

function actualizarResumen() {
    const entrada = document.getElementById("entrada");
    const salida = document.getElementById("salida");
    const resumen = document.getElementById("resumen-reserva");
    const precio = Number(formReserva.dataset.precio);

    //La salida como poco es el dia de despues de la entrada
    if (entrada.value) {
        const minimo = new Date(entrada.value);
        minimo.setUTCDate(minimo.getUTCDate() + 1); //en UTC para que no falle con el cambio de hora
        salida.min = minimo.toISOString().substring(0, 10);
    }

    let noches = 0;
    if (entrada.value && salida.value) {
        noches = Math.round((new Date(salida.value) - new Date(entrada.value)) / 86400000); //milisegundos que tiene un dia
    }

    if (noches > 0) {
        const total = (noches * precio).toLocaleString("es-ES", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
        const porNoche = precio.toLocaleString("es-ES", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
        let texto = " noches x ";
        if (noches === 1) {
            texto = " noche x ";
        }
        resumen.textContent = noches + texto + porNoche + " € = " + total + " € en total";
    } else {
        resumen.textContent = "Elige las fechas para ver el total.";
    }
}

//Si no eres inquilino no sale el formulario
if (formReserva) {
    document.getElementById("entrada").addEventListener("change", actualizarResumen);
    document.getElementById("salida").addEventListener("change", actualizarResumen);
    actualizarResumen();
}
