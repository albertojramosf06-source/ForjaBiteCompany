//Añadido nuevo para #80: marca en el menu la pagina en la que estas
const enlaces = document.querySelectorAll(".menu a");

for (const enlace of enlaces) {

    if (enlace.pathname === location.pathname) {
        enlace.setAttribute("aria-current", "page"); //asi tambien lo dice un lector de pantalla
    }

}