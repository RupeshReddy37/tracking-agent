import java.net.InetAddress;
public class Ja {
    public static void main(String[] args){
        String hostname = InetAddress.getLocalHost().getHostName();
        System.out.println(hostname);
    }
    
}
