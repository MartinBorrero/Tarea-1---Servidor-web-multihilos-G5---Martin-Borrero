import java.io.*;
import java.net.*;
import java.util.*;

public class ServidorWebMuiltiHilo implements Runnable {

    private Socket socketdeConexion;

    public ServidorWebMuiltiHilo(Socket socketdeConexion) {
        this.socketdeConexion = socketdeConexion;
    }

    public static void main(String argv[]) throws Exception {
        ServerSocket socketdeEscucha = new ServerSocket(6789);
        System.out.println("Servidor iniciado en el puerto 6789...");

        while (true) {
            Socket socketCliente = socketdeEscucha.accept();
            System.out.println("Nuevo usuario conectado desde: "
                    + socketCliente.getInetAddress());

            new Thread(new ServidorWebMuiltiHilo(socketCliente)).start();
        }
    }

    @Override
    public void run() {
        try {
            BufferedReader mensajeDesdeCliente =
                new BufferedReader(new InputStreamReader(socketdeConexion.getInputStream()));

            String lineaDeLaSolicitudHttp = mensajeDesdeCliente.readLine();
            if (lineaDeLaSolicitudHttp == null) {
                socketdeConexion.close();
                return;
            }

            StringTokenizer lineaSeparada = new StringTokenizer(lineaDeLaSolicitudHttp);

            if (!lineaSeparada.nextToken().equals("GET")) {
                socketdeConexion.close();
                return;
            }

            String nombreArchivo = lineaSeparada.nextToken();

            if (nombreArchivo.startsWith("/"))
                nombreArchivo = nombreArchivo.substring(1);

            File archivo = new File(nombreArchivo);

            // 🔇 Si el archivo NO existe, no pasa nada
            if (!archivo.exists() || archivo.isDirectory()) {
                socketdeConexion.close();
                return;
            }

            FileInputStream archivoDeEntrada = new FileInputStream(archivo);
            int cantidadDeBytes = (int) archivo.length();
            byte[] archivoEnBytes = new byte[cantidadDeBytes];
            archivoDeEntrada.read(archivoEnBytes);

            DataOutputStream mensajeParaCliente =
                new DataOutputStream(socketdeConexion.getOutputStream());

            mensajeParaCliente.writeBytes("HTTP/1.0 200 OK\r\n");

            // Soporte para favicon y otros tipos
            if (nombreArchivo.endsWith(".ico"))
                mensajeParaCliente.writeBytes("Content-Type: image/x-icon\r\n");
            else if (nombreArchivo.endsWith(".jpg"))
                mensajeParaCliente.writeBytes("Content-Type: image/jpeg\r\n");
            else if (nombreArchivo.endsWith(".gif"))
                mensajeParaCliente.writeBytes("Content-Type: image/gif\r\n");
            else
                mensajeParaCliente.writeBytes("Content-Type: text/html\r\n");

            mensajeParaCliente.writeBytes("Content-Length: " + cantidadDeBytes + "\r\n");
            mensajeParaCliente.writeBytes("\r\n");
            mensajeParaCliente.write(archivoEnBytes, 0, cantidadDeBytes);

            archivoDeEntrada.close();
            socketdeConexion.close();

        } catch (IOException e) {
            // Silencioso: el servidor no se cae
        }
    }
}
