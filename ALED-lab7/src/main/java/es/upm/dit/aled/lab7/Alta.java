package es.upm.dit.aled.lab7;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;



/**
 * Servlet implementation class Alta
 */
@WebServlet("/alta") //donde escucha el servlet
public class Alta extends HttpServlet {

    @Override
    public void init() {
    	if(getServletContext().getAttribute("repo") == null )
    		getServletContext().setAttribute("repo", new PacienteRepository(getServletContext()));
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//recupera un stream al fichero
		InputStream file = getServletContext().getResourceAsStream("/alta.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		
		//guarda el contenido del fichero en un String
		String pagina = "", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;
		
		//devuelve una respuesta al cliente
		PrintWriter out = response.getWriter();
		response.setContentType("text/html");
		out.println(pagina);
		out.close();
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//TODO
		//recuperar los datos que me envían
		String nombre = request.getParameter("nombre");
		String apellidos = request.getParameter("apellidos");
		String dni = request.getParameter("dni");
		Paciente paciente = new Paciente(nombre, apellidos, dni);
		
		//guarda en un String el contenido del fichero alta.html
		InputStream file = getServletContext().getResourceAsStream("/alta.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		String pagina = "", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;
		
		//comprobar si el paciente está guardado en repo
		PacienteRepository pr = (PacienteRepository) getServletContext().getAttribute("repo");
		if((pr.getPacientes().size() != 0) && (pr.findByDni(dni) != null)) { //si está, preparar la respuesta de error
			pagina = pagina.replace("<h2></h2>", "<h2>El paciente ya estaba en la lista</h2>");
		}
		else { //si no está, guardarlo y preparar la respuesta
			pr.addPaciente(paciente);
			pagina = pagina.replace("<h2></h2>", "<h2>El paciente se ha añadido correctamente</h2>");
		}
		
		//terminar la respuesta y enviarla
		PrintWriter out = response.getWriter();
		response.setContentType("text/html");
		out.println(pagina);
		out.close();
	}
}
