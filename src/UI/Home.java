package UI;

import Support.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;

public class Home {
    static JFrame jFrame=new JFrame();
    public Home() throws Exception{
        int gap = 1000*FileOpen.get_gap();
        int ft_size = FileOpen.get_fontSize();
        String welcome= FileOpen.get_welcome();
        String name=FileOpen.get_name()+"：";
        jFrame.setTitle("port："+FileOpen.get_port());
        jFrame.setIconImage(FileOpen.imageIcon.getImage());
        jFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        Font font=new Font(FileOpen.get_font(), Font.PLAIN,ft_size);
        
        jFrame.setSize(520, 600);
        jFrame.setLocationRelativeTo(null);

        
        JPanel mainPanel = new JPanel(new BorderLayout());

        
        JTextArea jTextArea = new JTextArea();
        jTextArea.setEditable(false);
        jTextArea.setFont(font);
        JScrollPane jScrollPane = new JScrollPane(jTextArea);
        mainPanel.add(jScrollPane, BorderLayout.CENTER);

        
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField jTextField = new JTextField();
        jTextField.setFont(font);
        jTextField.setPreferredSize(new Dimension(300, ft_size+20));
        JButton jButton = new JButton("submit");
        jButton.setBackground(Color.white);
        jButton.setFont(new Font(FileOpen.get_font(),Font.BOLD,ft_size));
        jButton.setFocusPainted(false);

        bottomPanel.add(jTextField, BorderLayout.CENTER);
        bottomPanel.add(jButton, BorderLayout.EAST);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        jFrame.add(mainPanel);
        jFrame.setVisible(true);

        
        Socket socket = new Socket(FileOpen.get_IP(), Integer.parseInt(FileOpen.get_port()));
        new Thread(() -> {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String response;
                while ((response = in.readLine()) != null) {
                    response=AES.decrypt(response);
                    if(response.equals("null")||response.length()<1)
                        continue;
                    MusicPlayer.msg();
                    jTextArea.append(response+"\n");
                    jScrollPane.getVerticalScrollBar().setValue(jScrollPane.getVerticalScrollBar().getMaximum());
                }
            } catch (Exception e) {
                System.out.println(e);
                jTextArea.append("! ! disconnected ! !"+"\n");
                try {socket.close();} catch (IOException ex) {throw new RuntimeException(ex);}
            }
        }).start();
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        new Thread(() -> {
            try {
                String userInput = AES.encrypt(welcome);
                out.println(userInput);
                while (true) {
                    Thread.sleep(gap);
                    System.gc();
                    out.println("null");
                }
            } catch (Exception e) {
                jTextArea.append("! ! disconnected ! !"+"\n");
                try {socket.close();} catch (IOException ex) {throw new RuntimeException(ex);}
            }
        }).start();

        jButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(jTextField.getText().length()>0) {
                    try {
                        if(jTextField.getText().equals("cls")){
                            jTextArea.setText("");
                            jTextField.setText("");
                            return;
                        }
                        String userInput = name+jTextField.getText();
                        userInput= AES.encrypt(userInput);
                        out.println(userInput);
                    }catch (Exception ignored){}
                    jTextField.setText("");
                }
            }
        });

        jTextField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                super.keyPressed(e);
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if(jTextField.getText().length()>0) {
                        try {
                            String userInput = name+jTextField.getText();
                            userInput= AES.encrypt(userInput);
                            out.println(userInput);
                        }catch (Exception ignored){}
                        jTextField.setText("");
                    }
                }
            }
        });

        jFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                int i=JOptionPane.showConfirmDialog(null, "exit", "end", JOptionPane.YES_NO_OPTION);
                if(i==JOptionPane.YES_OPTION) {
                    try {
                        socket.close();
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                    System.exit(0);
                }
            }
        });
    }
}
