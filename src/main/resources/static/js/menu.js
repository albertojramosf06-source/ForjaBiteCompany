//Añadido nuevo para #80: marca en el menu la parte de la web en la que estas
const enlaces = document.querySelectorAll(".menu a");
let marcado = false;

for (const enlace of enlaces) {

    if (enlace.pathname === location.pathname) {
        enlace.setAttribute("aria-current", "page"); //asi tambien lo dice un lector de pantalla
        marcado = true;
    }

}

//El inicio y la ficha no tienen enlace en el menu, pero son de alojamientos, que es el primero
if (!marcado) {
    enlaces[0].setAttribute("aria-current", "page");
}