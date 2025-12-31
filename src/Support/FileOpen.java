package Support;

import javax.swing.*;
import java.io.*;

public class FileOpen {
    private static final String place="data/config.ini";
    public static ImageIcon imageIcon;

    public static void initial(){
        imageIcon = new ImageIcon("data/icon.png");
    }

    public static String get_name(){
        String ret="";
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("name")){
                    s2=s.substring(5);
                    ret=s2;
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }

    public static boolean is_sever(){
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("sever")){
                    s2=s.substring(6);
                    if(s2.length()<3)
                        return false;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return true;
    }

    public static String get_IP(){
        String ret="";
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("ip") || s.startsWith("IP")){
                    s2=s.substring(3);
                    ret=s2;
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }

    public static String get_port(){
        String ret="";
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("port")){
                    s2=s.substring(5);
                    ret=s2;
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }

    public static int get_gap(){
        int ret=60;
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("gap")){
                    s2=s.substring(4);
                    ret= Integer.parseInt(s2);
                    if(ret<10||ret>120)
                        ret=60;
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }


    public static String get_font(){
        String ret="楷体";
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("font")){
                    s2=s.substring(5);
                    ret= s2;
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }
    public static int get_fontSize(){
        int ret=20;
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("size")){
                    s2=s.substring(5);
                    ret= Integer.parseInt(s2);
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }

    public static double get_vol(){
        double ret=0.5;
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("vol")){
                    s2=s.substring(4);
                    ret= Double.parseDouble(s2);
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }

    public static String get_key(){
        String ret="";
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("key")){
                    s2=s.substring(4);
                    ret=s2;
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }

    public static String get_welcome(){
        String ret="";
        File file = new File(place);
        try {
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String s, s2;
            while ((s = br.readLine()) != null) {
                if (s.startsWith("welcome")){
                    s2=s.substring(8);
                    ret=s2;
                    break;
                }
            }
            br.close();
            fr.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        return ret;
    }
}

