import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Locale;

public class MediFind extends JFrame {
    private static final String DIR = "medifind_data";
    private static final String MEDICINES = DIR + File.separator + "medicines.txt";
    private static final String USERS = DIR + File.separator + "users.txt";
    private final ArrayList<Medicine> medicines = new ArrayList<>();
    private DefaultTableModel model;
    private JTable table;
    private JTextField search;
    private JComboBox<String> category;
    private String currentUser = "Guest";
    private boolean isAdmin = false;

    static class Medicine {
        String name, category, pharmacy, address, phone;
        double price;
        int stock;
        Medicine(String n, String c, String p, String a, String ph, double pr, int s) {
            name=n; category=c; pharmacy=p; address=a; phone=ph; price=pr; stock=s;
        }
        String availability() { return stock > 0 ? "Available" : "Unavailable"; }
        String saveLine() {
            return String.join("|", name, category, pharmacy, address, phone,
                    Double.toString(price), Integer.toString(stock));
        }
        static Medicine parse(String line) {
            String[] x=line.split("\\|",-1);
            if(x.length!=7) return null;
            try { return new Medicine(x[0],x[1],x[2],x[3],x[4],
                    Double.parseDouble(x[5]),Integer.parseInt(x[6])); }
            catch(Exception e) { return null; }
        }
    }

    public MediFind() {
        setTitle("MediFind - Medicine Availability Finder");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000,600); setMinimumSize(new Dimension(820,500));
        setLocationRelativeTo(null);
        new File(DIR).mkdirs();
        loadMedicines();
        if(medicines.isEmpty()) {
            medicines.add(new Medicine("Paracetamol","Pain Relief","City Care Pharmacy",
                    "Main Road, Mangalagiri","9876500001",25,40));
            medicines.add(new Medicine("Cetirizine","Cold & Flu","Health Plus Medicals",
                    "Market Street, Mangalagiri","9876500002",18,0));
            medicines.add(new Medicine("Vitamin C","Vitamins","City Care Pharmacy",
                    "Main Road, Mangalagiri","9876500001",60,15));
            saveMedicines();
        }
        welcome();
    }

    private void welcome() {
        JPanel p=new JPanel(new GridBagLayout());
        p.setBackground(new Color(237,247,250));
        GridBagConstraints g=new GridBagConstraints(); g.gridx=0; g.insets=new Insets(12,12,12,12);
        JLabel title=new JLabel("MediFind");
        title.setFont(new Font("Arial",Font.BOLD,40)); title.setForeground(new Color(20,110,135));
        g.gridy=0; p.add(title,g);
        JLabel sub=new JLabel("Medicine Availability Finder");
        sub.setFont(new Font("Arial",Font.PLAIN,19)); g.gridy++; p.add(sub,g);
        JButton login=new JButton("User Login"), register=new JButton("Register"), admin=new JButton("Admin Login");
        JPanel buttons=new JPanel(); buttons.setOpaque(false);
        buttons.add(login); buttons.add(register); buttons.add(admin);
        g.gridy++; p.add(buttons,g);
        login.addActionListener(e->userLogin());
        register.addActionListener(e->register());
        admin.addActionListener(e->adminLogin());
        setContentPane(p); revalidate(); repaint();
    }

    private void userLogin() {
        JTextField u=new JTextField(); JPasswordField pw=new JPasswordField();
        Object[] f={"Username:",u,"Password:",pw};
        if(JOptionPane.showConfirmDialog(this,f,"User Login",JOptionPane.OK_CANCEL_OPTION)!=0)return;
        if(validUser(u.getText().trim(),new String(pw.getPassword()))) {
            currentUser=u.getText().trim(); isAdmin=false; home();
        } else msg("Invalid username or password.");
    }

    private void register() {
        JTextField u=new JTextField(); JPasswordField pw=new JPasswordField();
        Object[] f={"Create username:",u,"Create password:",pw};
        if(JOptionPane.showConfirmDialog(this,f,"Register",JOptionPane.OK_CANCEL_OPTION)!=0)return;
        String name=u.getText().trim(), pass=new String(pw.getPassword());
        if(name.isEmpty()||pass.isEmpty()){msg("Enter both username and password.");return;}
        if(userExists(name)){msg("That username already exists.");return;}
        try(PrintWriter out=new PrintWriter(new FileWriter(USERS,true))){
            out.println(name+"|"+pass); msg("Registration successful. Please log in.");
        }catch(IOException ex){msg("Unable to save user.");}
    }

    private void adminLogin() {
        JTextField u=new JTextField("admin"); JPasswordField pw=new JPasswordField();
        Object[] f={"Admin username:",u,"Admin password:",pw};
        if(JOptionPane.showConfirmDialog(this,f,"Admin Login",JOptionPane.OK_CANCEL_OPTION)!=0)return;
        if(u.getText().trim().equals("admin") && new String(pw.getPassword()).equals("admin123")){
            currentUser="Administrator"; isAdmin=true; home();
        } else msg("Invalid admin login.");
    }

    private void home() {
        JPanel root=new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JPanel top=new JPanel(new BorderLayout());
        JLabel welcome=new JLabel("Welcome, "+currentUser);
        welcome.setFont(new Font("Arial",Font.BOLD,23));
        JButton logout=new JButton("Logout");
        top.add(welcome,BorderLayout.WEST); top.add(logout,BorderLayout.EAST);
        logout.addActionListener(e->{currentUser="Guest";isAdmin=false;welcome();});
        root.add(top,BorderLayout.NORTH);

        JPanel searchPanel=new JPanel(new FlowLayout(FlowLayout.LEFT));
        search=new JTextField(18);
        category=new JComboBox<>(new String[]{"All Categories","Pain Relief","Cold & Flu","Vitamins","Digestive Health","Other"});
        JButton find=new JButton("Search"), all=new JButton("Show All");
        searchPanel.add(new JLabel("Medicine:")); searchPanel.add(search);
        searchPanel.add(new JLabel("Category:")); searchPanel.add(category);
        searchPanel.add(find); searchPanel.add(all);

        String[] cols={"Medicine","Category","Status","Price (Rs.)","Pharmacy","Address","Contact","Stock"};
        model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model); table.setRowHeight(25); table.setAutoCreateRowSorter(true);
        JPanel center=new JPanel(new BorderLayout(5,8));
        center.add(searchPanel,BorderLayout.NORTH); center.add(new JScrollPane(table),BorderLayout.CENTER);
        root.add(center,BorderLayout.CENTER);

        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if(isAdmin){
            JButton add=new JButton("Add Medicine"), edit=new JButton("Update Selected"), del=new JButton("Delete Selected");
            bottom.add(add);bottom.add(edit);bottom.add(del);
            add.addActionListener(e->addMedicine()); edit.addActionListener(e->editMedicine()); del.addActionListener(e->deleteMedicine());
        } else bottom.add(new JLabel("Availability depends on records entered by the administrator."));
        root.add(bottom,BorderLayout.SOUTH);
        find.addActionListener(e->doSearch()); search.addActionListener(e->doSearch());
        all.addActionListener(e->{search.setText("");category.setSelectedIndex(0);display(medicines);});
        setContentPane(root); display(medicines); revalidate(); repaint();
    }

    private void doSearch() {
        String q=search.getText().trim().toLowerCase(Locale.ROOT);
        String c=(String)category.getSelectedItem();
        ArrayList<Medicine> found=new ArrayList<>();
        for(Medicine m:medicines)
            if(m.name.toLowerCase(Locale.ROOT).contains(q) &&
               (c.equals("All Categories")||m.category.equalsIgnoreCase(c))) found.add(m);
        display(found);
        if(found.isEmpty())msg("No matching medicine found in local records.");
    }

    private void display(ArrayList<Medicine> list) {
        model.setRowCount(0);
        for(Medicine m:list)model.addRow(new Object[]{m.name,m.category,m.availability(),
                String.format("%.2f",m.price),m.pharmacy,m.address,m.phone,m.stock});
    }

    private Medicine form(Medicine old) {
        JTextField n=new JTextField(old==null?"":old.name);
        JComboBox<String> c=new JComboBox<>(new String[]{"Pain Relief","Cold & Flu","Vitamins","Digestive Health","Other"});
        JTextField p=new JTextField(old==null?"":old.pharmacy), a=new JTextField(old==null?"":old.address);
        JTextField ph=new JTextField(old==null?"":old.phone), price=new JTextField(old==null?"":""+old.price);
        JTextField stock=new JTextField(old==null?"":""+old.stock);
        if(old!=null)c.setSelectedItem(old.category);
        Object[] fields={"Medicine name:",n,"Category:",c,"Pharmacy:",p,"Address:",a,
                "Contact:",ph,"Price (Rs.):",price,"Stock quantity:",stock};
        if(JOptionPane.showConfirmDialog(this,fields,old==null?"Add Medicine":"Update Medicine",
                JOptionPane.OK_CANCEL_OPTION)!=0)return null;
        try {
            if(n.getText().trim().isEmpty()||p.getText().trim().isEmpty())throw new Exception();
            double cost=Double.parseDouble(price.getText().trim());
            int qty=Integer.parseInt(stock.getText().trim());
            if(cost<0||qty<0)throw new Exception();
            return new Medicine(n.getText().trim(),(String)c.getSelectedItem(),p.getText().trim(),
                    a.getText().trim(),ph.getText().trim(),cost,qty);
        }catch(Exception ex){msg("Please enter valid details, price and stock.");return null;}
    }

    private void addMedicine(){Medicine m=form(null);if(m!=null){medicines.add(m);saveMedicines();display(medicines);}}
    private Medicine selected() {
        int row=table.getSelectedRow(); if(row<0){msg("Select a row first.");return null;}
        row=table.convertRowIndexToModel(row);
        String n=(String)model.getValueAt(row,0), p=(String)model.getValueAt(row,4);
        for(Medicine m:medicines)if(m.name.equals(n)&&m.pharmacy.equals(p))return m;
        return null;
    }
    private void editMedicine(){
        Medicine old=selected();if(old==null)return;
        Medicine m=form(old);if(m!=null){medicines.set(medicines.indexOf(old),m);saveMedicines();display(medicines);}
    }
    private void deleteMedicine(){
        Medicine m=selected();if(m!=null&&JOptionPane.showConfirmDialog(this,"Delete "+m.name+"?",
                "Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            medicines.remove(m);saveMedicines();display(medicines);
        }
    }

    private void loadMedicines(){
        File f=new File(MEDICINES);if(!f.exists())return;
        try(BufferedReader r=new BufferedReader(new FileReader(f))){
            String line;while((line=r.readLine())!=null){Medicine m=Medicine.parse(line);if(m!=null)medicines.add(m);}
        }catch(IOException e){msg("Could not load medicine records.");}
    }
    private void saveMedicines(){
        try(PrintWriter w=new PrintWriter(new FileWriter(MEDICINES))){
            for(Medicine m:medicines)w.println(m.saveLine());
        }catch(IOException e){msg("Could not save medicine records.");}
    }
    private boolean validUser(String u,String p){
        File f=new File(USERS);if(!f.exists())return false;
        try(BufferedReader r=new BufferedReader(new FileReader(f))){
            String line;while((line=r.readLine())!=null){String[] x=line.split("\\|",-1);
                if(x.length==2&&x[0].equals(u)&&x[1].equals(p))return true;}
        }catch(IOException ignored){}return false;
    }
    private boolean userExists(String u){
        File f=new File(USERS);if(!f.exists())return false;
        try(BufferedReader r=new BufferedReader(new FileReader(f))){
            String line;while((line=r.readLine())!=null){String[] x=line.split("\\|",-1);
                if(x.length==2&&x[0].equals(u))return true;}
        }catch(IOException ignored){}return false;
    }
    private void msg(String s){JOptionPane.showMessageDialog(this,s,"MediFind",JOptionPane.INFORMATION_MESSAGE);}

    public static void main(String[] args){
        SwingUtilities.invokeLater(()->new MediFind().setVisible(true));
    }
}
