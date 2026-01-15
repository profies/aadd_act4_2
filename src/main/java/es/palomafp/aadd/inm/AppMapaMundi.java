package es.palomafp.aadd.inm;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import es.palomafp.aadd.inm.dao.IContinenteDAO;
import es.palomafp.aadd.inm.dao.IPaisDAO;
import es.palomafp.aadd.inm.dao.hbm.ContinenteDaoHibernate;
import es.palomafp.aadd.inm.dao.hbm.PaisDaoHibernate;
import es.palomafp.aadd.inm.dao.jpa.ContinenteDaoJPA;
import es.palomafp.aadd.inm.dao.jpa.PaisDaoJPA;
import es.palomafp.aadd.inm.vo.Continente;
import es.palomafp.aadd.inm.vo.Pais;

/**
 *
 * GestorMapaMundi: Clase que accede a información de la BBDD MapaMundi.
 * 
 * @author Isidoro Nevares Martín - IES Virgen de la Paloma
 * @date 26 sept 2025
 */

public class AppMapaMundi {

	public static void main(String[] args) {
		AppMapaMundi app = new AppMapaMundi();

		app.cargarBandera();

		// app.migrarMapaMundiDeMySQLaObjectDB();
	}

	private void cargarBandera() {
		String nombrePais = "España";
		String urlImagenBandera = "https://img.freepik.com/foto-gratis/bandera-espana_1401-228.jpg";

		// Obtener la lista de Paises desde la BBDD MySQL (Hibernate)
		IPaisDAO iPaisDAO = new PaisDaoHibernate();
		Pais pais = iPaisDAO.obtenerPaisPorNombre(nombrePais);

		if (pais != null) {
			byte[] imagenBandera = getBytesFromURL(urlImagenBandera);

			// Cargar la bandera en MySQL
			pais.setImagenBadera(imagenBandera);
			iPaisDAO.actualizarPais(pais);

			// Cargar la bandera en ObjectDB
			iPaisDAO = new PaisDaoJPA();
			iPaisDAO.actualizarPais(pais);
		}
	}

	private void migrarMapaMundiDeMySQLaObjectDB() {
		// Se migra primeramente la información de los continentes
		migrarContinentes();

		// A continuación, se migra la información de los países
		migrarPaises();
	}

	private void migrarContinentes() {
		// Obtener la lista de continentes desde la BBDD MySQL (Hibernate)
		IContinenteDAO iContinenteDAO = new ContinenteDaoHibernate();
		List<Continente> listadoContinentes = iContinenteDAO.obtenerListaContientes();

		if (listadoContinentes != null) {

			// Guardar la lista de continentes en la BBDD ObjectDB
			iContinenteDAO = new ContinenteDaoJPA();

			for (Continente continente : listadoContinentes) {
				// Comprobar si el continente ya existe en la BBDD ObjectDB
				Continente continenteODB = iContinenteDAO.obtenerContinentePorID(continente.getCodigo());

				// Si no existe, crearlo; si existe, actualizarlo
				if (continenteODB == null) {
					iContinenteDAO.crearContinente(continente);
				} else {
					iContinenteDAO.actualizarContinente(continente);
				}
			}
		}
	}

	private void migrarPaises() {
		// Obtener la lista de Paises desde la BBDD MySQL (Hibernate)
		IPaisDAO iPaisDAO = new PaisDaoHibernate();
		List<Pais> listaPaises = iPaisDAO.obtenerListaPaises();

		if (listaPaises != null) {

			// Guardar la lista de Paises en la BBDD ObjectDB
			iPaisDAO = new PaisDaoJPA();

			for (Pais pais : listaPaises) {
				// Comprobar si el país ya existe en la BBDD ObjectDB
				Pais paisODB = iPaisDAO.obtenerPaisPorID(pais.getIdentificador());

				// Si no existe, crearlo; si existe, actualizarlo
				if (paisODB == null) {
					iPaisDAO.crearPais(pais);
				} else {
					iPaisDAO.actualizarPais(pais);
				}
			}
		}
	}

	private byte[] getBytesFromURL(String textoURL) {
		byte[] bytesImagen = null;
		URI url = null;
		try {
			url = new URI(textoURL);
			HttpURLConnection urlConnection = (HttpURLConnection) url.toURL().openConnection();
			urlConnection.addRequestProperty("User-Agent", "Mozilla");
			InputStream inputStream = urlConnection.getInputStream();
			ByteArrayOutputStream outStream = new ByteArrayOutputStream();
			byte[] buffer = new byte[1024];
			int len = 0;
			while ((len = inputStream.read(buffer)) != -1) {
				outStream.write(buffer, 0, len);
			}
			inputStream.close();
			bytesImagen = outStream.toByteArray();
		} catch (IOException | URISyntaxException e) {
			e.printStackTrace();
		}
		return bytesImagen;
	}
}