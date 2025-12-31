package UI;

import Support.FileOpen;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.*;

public class BroadcastServer {
    private static final int PORT = Integer.parseInt(FileOpen.get_port());
    private static final List<Socket> clientSockets = Collections.synchronizedList(new ArrayList<>());
    private static ExecutorService pool = Executors.newCachedThreadPool();
    private static JFrame jFrame=new JFrame();
    private static JTextArea jTextArea = new JTextArea();

    public BroadcastServer() {
        jFrame.setTitle("server");
        jFrame.setSize(400,600);
        jFrame.setLocationRelativeTo(null);
        jFrame.setIconImage(FileOpen.imageIcon.getImage());
        jFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        
        JPanel mainPanel = new JPanel(new BorderLayout());

        
        jTextArea.setEditable(false);
        JScrollPane jScrollPane = new JScrollPane(jTextArea);
        mainPanel.add(jScrollPane, BorderLayout.CENTER);

        jFrame.add(mainPanel);
        jFrame.setVisible(true);

        jFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int i=JOptionPane.showConfirmDialog(null, "shutdown！", "exit", JOptionPane.YES_NO_OPTION);
                if(i==JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            jTextArea.append("port is：" + PORT+"\n");
            System.out.println("port is：" + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                clientSockets.add(clientSocket);
                System.out.println("client in：" + clientSocket.getInetAddress());
                pool.execute(new ClientHandler(clientSocket));
                System.out.println("links：" + clientSockets.size());
                System.gc();
            }
        } catch (IOException e) {
            System.out.println(e);
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader in;

        public ClientHandler(Socket socket) throws IOException {
            this.socket = socket;
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        }

        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println("MSG: " + message);
                    broadcast(message);
                }
            } catch (IOException e) {
                System.out.println("disconnect");
            } finally {
                try {
                    clientSockets.remove(socket);
                    socket.close();
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }

        private void broadcast(String message) {
            synchronized (clientSockets) {
                Iterator<Socket> iterator = clientSockets.iterator();
                while (iterator.hasNext()) {
                    Socket client = iterator.next();
                    try {
                        if (!client.isClosed()) {
                            PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                            out.println(message);
                            System.out.println(client.getInetAddress());
                        }
                    } catch (IOException e) {
                        iterator.remove();
                        System.out.println("remove all");
                    }
                }
            }
        }
    }
}
