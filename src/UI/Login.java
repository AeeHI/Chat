package UI;

import Support.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Login {
    public Login(){

        JFrame jFrame=new JFrame("Login");
        jFrame.setSize(600,480);
        jFrame.setResizable(false);
        jFrame.setLocationRelativeTo(null);
        jFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        ImageIcon imageIcon_b=new ImageIcon("data/login.jpg");
        //imageIcon_b.setImage(imageIcon_b.getImage().getScaledInstance(600,600,Image.SCALE_DEFAULT));
        JLabel jLabel_b=new JLabel(imageIcon_b);
        jLabel_b.setBounds(0,0,600,450);
        JPanel jPanel=new JPanel(null);

        String info = "<html>config<br><br>IN："+FileOpen.get_port()+"</html>";
        JLabel jLabel = new JLabel(info);
        jLabel.setFont(new Font("楷体",Font.PLAIN,36));
        jLabel.setBounds(50,50,500,150);
        jPanel.add(jLabel);

        JLabel jButton=new JLabel(new ImageIcon("data/start.gif"));
        jButton.setBounds(160,200,256,256);
        jPanel.add(jButton);

        try {
            PrintStream fileOut = new PrintStream(Files.newOutputStream(Paths.get("data/log.txt")));
            System.setOut(fileOut);
        }catch (Exception ignored){}

        FileOpen.initial();
        jFrame.setIconImage(FileOpen.imageIcon.getImage());

        jPanel.add(jLabel_b);
        jFrame.add(jPanel);
        jFrame.setVisible(true);
        jFrame.requestFocus();

        MusicPlayer.initial();
        AES.initial();

        jButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    if(FileOpen.is_sever())
                        new BroadcastServer();
                    else
                        new Home();
                    jFrame.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex, "error", JOptionPane.INFORMATION_MESSAGE);
                    System.exit(0);
                }
            }
        });

    }
}
