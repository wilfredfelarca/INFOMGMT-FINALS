import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;


public class Q4_template {
    public static String query1(){
        return "SELECT thesis_title, adviser_rating FROM ThesisGroups "
             + "WHERE (thesis_title LIKE ? OR thesis_title LIKE ?) AND adviser = ?";
    }

    public static ResultSet prep1(Connection con, String sql_query,
            String param1, String param2, int param3){
        try{
            PreparedStatement ps = con.prepareStatement(sql_query);
            ps.setString(1, param1);
            ps.setString(2, param2);
            ps.setInt(3, param3);
            return ps.executeQuery();
        }catch(Exception e){
            System.out.println("ERROR");
            return null;
        }
    }

    public static void prep2(ResultSet rs,String str_name, String num_name){
        try{
            while(rs.next()){
                printQuery(rs.getString(str_name), rs.getFloat(num_name));
            }
        }catch(Exception e){
            System.out.println("Error!");
        }
    }

    public static String query2(){
        return "SELECT a.name, AVG(t.adviser_rating) AS average_grade "
             + "FROM Advisers a JOIN ThesisGroups t ON a.id = t.adviser "
             + "WHERE t.adviser_rating < 70 GROUP BY a.name";
    }

    public static void statement3(Connection con, int adviser,
            String thesis_title, int thesis_grade, int adviser_rating){
        try{
            String sql = "INSERT INTO ThesisGroups "
                       + "(adviser, thesis_title, thesis_grade, adviser_rating) "
                       + "VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, adviser);
            ps.setString(2, thesis_title);
            ps.setInt(3, thesis_grade);
            ps.setInt(4, adviser_rating);
            ps.executeUpdate();
        }catch(Exception e){
            System.out.println("Error!");
        }
    }

    public static void printQuery(String str_val, float num_val){
        System.out.printf("%35s | %.2f\n",str_val, num_val);
    }

    public static void main(String[] args) {
        final String url  = "jdbc:mysql://localhost:3306/Grades";
        final String user = "root";
        final String pass = "iacademy1$";

        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, user, pass);

            int choice;
            Scanner sc = new Scanner(System.in);
            do{
                System.out.println("1 - view simple");
                System.out.println("2 - view aggregate");
                System.out.println("3 - insert");
                System.out.println("4 - exit");
                System.out.print("Choose option: ");
                choice = sc.nextInt();

                String sql_statement;
                PreparedStatement ps;
                ResultSet rs;
                String category, description;
                int id;
                switch(choice){
                    case 1:
                        sql_statement = query1();
                        rs = prep1(con,sql_statement,"%J2ME%","%SupaBase%",2);
                        if(rs!=null){
                            System.out.printf("%35s | %s\n","Title","Rating");
                            prep2(rs,"thesis_title","adviser_rating");
                        }
                        break;
                    case 2:
                        try{
                            sql_statement = query2();
                            rs =  con.createStatement().executeQuery(sql_statement);
                            System.out.printf("%35s | %s\n","Adviser","Grade");
                            prep2(rs,"name","average_grade");
                        }catch(Exception e){
                            System.out.println("Error occured");
                        }
                        break;
                    case 3:
                        statement3(con,2,"NEW THESIS for J2ME",97,99);
                        break;
                    case 4:
                        System.out.println("Exit and Close");
                        break;
                    default:
                        System.out.println("Select correct choice!");
                }
            }while(choice!=4);
            con.close();
            sc.close();
        }catch(Exception e){
            System.out.println("Error occured");
        }
    }
}