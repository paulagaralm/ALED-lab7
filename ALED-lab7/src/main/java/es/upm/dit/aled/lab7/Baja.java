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
 * Servlet implementation class Baja
 */
@WebServlet("/baja") //donde escucha el servlet
public class Baja extends HttpServlet {
	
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
		InputStream file = getServletContext().getResourceAsStream("/baja.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		
		//guarda el contenido del fichero en un String
		String pagina = "", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;
		
		//recuperar los pacientes registrados
		PacienteRepository pr = (PacienteRepository) getServletContext().getAttribute("repo");
		String option = "";
		for(Paciente p : pr.getPacientes()) {
			option += "<option value='" + p.getDni() + "'>" + p.getNombre() + " " + p.getApellido() + "</option>";
		}
		pagina = pagina.replace("<option></option>", option);
		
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
		//recuperar el dni del paciente seleccionado
		String paciente = request.getParameter("paciente");
		
		//comprobar si el paciente está guardado en repo
		PacienteRepository pr = (PacienteRepository) getServletContext().getAttribute("repo");
		boolean registrado = false;
		for(Paciente p : pr.getPacientes()) {
			if(p.getDni().equals(paciente)) { //si está guardado
				registrado = true;
				break;
			}
		}
		String print = "";
		if(registrado) {
			pr.removePaciente(paciente);
			print = "<h2 style='color: green;'>El paciente " + paciente + " ha sido dado de baja</h2>";
		}
		else if(paciente != null){
			print = "<h2 style='color: red;'>El paciente " + paciente + " no estaba registrado</h2>";
		}
		else {
			print = "<h2 style='color: red;'>No hay ningún paciente seleccionado</h2>";
		}
		
		//guarda en un String el contenido del fichero baja.html
		InputStream file = getServletContext().getResourceAsStream("/baja.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		String pagina = "", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;
		String option = "";
		for(Paciente p : pr.getPacientes()) {
			option += "<option value='" + p.getDni() + "'>" + p.getNombre() + " " + p.getApellido() + "</option>";
		}
		pagina = pagina.replace("<option></option>", option);
		pagina = pagina.replace("<h2></h2>", print);
		
		//terminar la respuesta y enviarla
		PrintWriter out = response.getWriter();
		response.setContentType("text/html");
		out.println(pagina);
		out.close();
	}

}
