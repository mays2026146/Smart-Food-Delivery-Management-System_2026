package com.smartfood.presentation;

import com.smartfood.domain.*;
import com.smartfood.persistence.DriverRepository;
import com.smartfood.notification.InAppNotificationService;
import com.smartfood.persistence.DriverAssignmentRepository;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Manager-only driver roster, vehicle capabilities, battery and manual availability controls. */
public class DriverManagementUI extends JFrame {
    private final DriverRepository repository;
    private final DriverAssignmentRepository assignments;
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"رقم السائق","الاسم","نوع المركبة","المسافة (كم)","الوقت المتوقع","أقصى مسافة (كم)","السعة (صنف)","البطارية %","الحالة"},0) { @Override public boolean isCellEditable(int r,int c){return false;} };
    private final JTable table = new JTable(model);
    public DriverManagementUI(User user, DriverRepository repository) { this(user, repository, new DriverAssignmentRepository()); }
    public DriverManagementUI(User user, DriverRepository repository, DriverAssignmentRepository assignments) {
        if(user==null||user.getRole()!=UserRole.MANAGER)throw new SecurityException("هذه الشاشة مخصصة للمدير فقط");
        this.repository=repository;this.assignments=assignments;setTitle("Smart Food | إدارة السائقين");setSize(1120,560);setMinimumSize(new Dimension(900,460));setLocationRelativeTo(null);setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(12,12));root.setBackground(UiStyle.CREAM);root.setBorder(new EmptyBorder(20,22,20,22));
        JLabel title=new JLabel("إدارة السائقين والمركبات والحالات");title.setFont(UiStyle.TITLE);title.setForeground(UiStyle.ORANGE_DARK);root.add(title,BorderLayout.NORTH);
        table.setRowHeight(30);table.getTableHeader().setFont(UiStyle.MEDIUM);root.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,4));buttons.setOpaque(false);
        JButton available=UiStyle.button("تعيين كمتفرّغ",true);available.addActionListener(e->setSelectedStatus(DriverStatus.AVAILABLE));
        JButton busy=UiStyle.button("تعيين كمشغول",false);busy.addActionListener(e->setSelectedStatus(DriverStatus.BUSY));
        JButton battery=UiStyle.button("تحديث بطارية EV",false);battery.addActionListener(e->updateBattery());
        JButton add=UiStyle.button("إضافة سائق +",true);add.addActionListener(e->addDriver());
        JButton refresh=UiStyle.button("تحديث القائمة",false);refresh.addActionListener(e->refresh());
        buttons.add(new JLabel("حددي السائق أولاً:"));buttons.add(available);buttons.add(busy);buttons.add(battery);buttons.add(refresh);buttons.add(add);root.add(buttons,BorderLayout.SOUTH);
        UiStyle.rtl(root);setContentPane(root);refresh();
    }
    private void refresh(){model.setRowCount(0);for(Driver d:repository.findAll())model.addRow(new Object[]{d.getId(),d.getName(),arabicType(d.getType()),d.getDistanceFromRestaurantKm(),d.getEstimatedMinutes(),d.getMaxDeliveryDistanceKm(),d.getMaxOrderItems(),d.getType()==DriverType.ELECTRIC_VEHICLE?d.getBatteryPercent():"—",d.getStatus()==DriverStatus.AVAILABLE?"متفرّغ (AVAILABLE)":"مشغول (BUSY)"});}
    private String arabicType(DriverType t){switch(t){case BICYCLE:return "دراجة";case MOTORCYCLE:return "دراجة نارية";case CAR:return "سيارة";default:return "مركبة كهربائية";}}
    private Driver selected(){int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"حددي سائقاً من الجدول أولاً");return null;}String id=String.valueOf(model.getValueAt(table.convertRowIndexToModel(row),0));return repository.findAll().stream().filter(d->d.getId().equals(id)).findFirst().orElse(null);}
    private void setSelectedStatus(DriverStatus status){Driver selected=selected();if(selected==null)return;
        if(status==DriverStatus.AVAILABLE && assignments.isDriverAssigned(selected.getId())){JOptionPane.showMessageDialog(this,"لا يمكن تحرير السائق يدوياً لأنه مرتبط بطلب نشط. غيّري حالة الطلب إلى DELIVERED أولاً.","السائق مرتبط بطلب",JOptionPane.WARNING_MESSAGE);return;}
        List<Driver> all=repository.findAll();for(Driver d:all)if(d.getId().equals(selected.getId()))d.setStatus(status);repository.saveAll(all);new InAppNotificationService().notifyAllCustomers("تحديث أسطول التوصيل", "حدّث المدير حالة السائق "+selected.getName()+" إلى "+status+".");refresh();JOptionPane.showMessageDialog(this,"تم تحديث حالة "+selected.getName()+" إلى "+status); }
    private void updateBattery(){Driver selected=selected();if(selected==null)return;if(selected.getType()!=DriverType.ELECTRIC_VEHICLE){JOptionPane.showMessageDialog(this,"مستوى البطارية ينطبق على المركبات الكهربائية فقط.");return;}String value=JOptionPane.showInputDialog(this,"أدخلي مستوى البطارية من 0 إلى 100",Double.toString(selected.getBatteryPercent()));if(value==null)return;try{List<Driver> all=repository.findAll();for(Driver d:all)if(d.getId().equals(selected.getId()))d.setBatteryPercent(Double.parseDouble(value.trim()));repository.saveAll(all);new InAppNotificationService().notifyAllCustomers("تحديث مركبة كهربائية", "حدّث المدير مستوى بطارية السائق "+selected.getName()+".");refresh();}catch(Exception ex){JOptionPane.showMessageDialog(this,"قيمة البطارية غير صحيحة: "+ex.getMessage(),"خطأ",JOptionPane.ERROR_MESSAGE);}}
    private void addDriver(){
        JTextField id=new JTextField(),name=new JTextField(),distance=new JTextField("1.0"),minutes=new JTextField("10"),battery=new JTextField("100"),capacity=new JTextField("10"),maxDistance=new JTextField("20");JComboBox<DriverType> type=new JComboBox<>(DriverType.values());
        type.addActionListener(e->{DriverType t=(DriverType)type.getSelectedItem();if(t==DriverType.BICYCLE){capacity.setText("5");maxDistance.setText("5");}else if(t==DriverType.MOTORCYCLE){capacity.setText("10");maxDistance.setText("20");}else if(t==DriverType.CAR){capacity.setText("50");maxDistance.setText("100");}else{capacity.setText("20");maxDistance.setText("35");}battery.setEnabled(t==DriverType.ELECTRIC_VEHICLE);});battery.setEnabled(false);
        JPanel form=new JPanel(new GridLayout(0,2,8,8));form.add(new JLabel("رقم السائق"));form.add(id);form.add(new JLabel("اسم السائق"));form.add(name);form.add(new JLabel("نوع المركبة"));form.add(type);form.add(new JLabel("المسافة عن المطعم (كم)"));form.add(distance);form.add(new JLabel("وقت التوصيل المتوقع (دقيقة)"));form.add(minutes);form.add(new JLabel("أقصى مسافة توصيل (كم)"));form.add(maxDistance);form.add(new JLabel("سعة الطلب بعدد الأصناف"));form.add(capacity);form.add(new JLabel("بطارية المركبة الكهربائية %"));form.add(battery);
        if(JOptionPane.showConfirmDialog(this,form,"إضافة سائق جديد",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;
        try{DriverType selectedType=(DriverType)type.getSelectedItem();double km=Double.parseDouble(distance.getText().trim()),mins=Double.parseDouble(minutes.getText().trim()),bat=Double.parseDouble(battery.getText().trim()),maxKm=Double.parseDouble(maxDistance.getText().trim());int cap=Integer.parseInt(capacity.getText().trim());Driver driver=new Driver(id.getText().trim(),name.getText().trim(),selectedType,km,mins,bat,cap,maxKm);repository.add(driver);new InAppNotificationService().notifyAllCustomers("إضافة سائق", "أضاف المدير سائق توصيل جديداً إلى الأسطول.");refresh();JOptionPane.showMessageDialog(this,"تمت إضافة السائق. الحالة الابتدائية AVAILABLE.");}
        catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"تعذرت إضافة السائق",JOptionPane.ERROR_MESSAGE);}
    }
}
