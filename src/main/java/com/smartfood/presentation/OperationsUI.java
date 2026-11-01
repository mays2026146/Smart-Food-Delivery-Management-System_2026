package com.smartfood.presentation;
import com.smartfood.notification.CompositeNotificationService;
import com.smartfood.notification.EmailNotificationService;
import com.smartfood.application.OrderLifecycleService;
import com.smartfood.domain.*;
import com.smartfood.delivery.DriverAssignmentService;
import com.smartfood.notification.ConsoleNotificationService;
import com.smartfood.notification.NotificationService;
import com.smartfood.notification.InAppNotificationService;
import com.smartfood.payment.*;
import com.smartfood.persistence.*;
import com.smartfood.strategy.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;

/** Manager dashboard for order lifecycle, driver assignment, driver roster, pricing and cash payments. */
public class OperationsUI extends JFrame {
 private final User manager;
 private final PaymentProcessingService paymentProcessingService;
 private final OrderRepository orders = new OrderRepository(Path.of("data","orders.dat"));
 private final NotificationService notifications = createNotificationService();

 private static NotificationService createNotificationService() {
     String username = System.getenv("EMAIL_USERNAME");
     String password = System.getenv("EMAIL_PASSWORD");

     // إذا إعدادات البريد غير موجودة، استخدم الإشعارات المحلية فقط
     if (username == null || username.isBlank()
             || password == null || password.isBlank()) {

         System.out.println("Email is not configured. Using console notifications.");
         return new ConsoleNotificationService();
     }

     try {
         return new CompositeNotificationService(
                 new ConsoleNotificationService(),
                 EmailNotificationService.fromEnvironment()
         );
     } catch (IllegalArgumentException ex) {
         System.err.println("Email configuration error: " + ex.getMessage());
         return new ConsoleNotificationService();
     }
 }
 private final DriverRepository driverRepository = new DriverRepository();
 private final DriverAssignmentRepository assignmentRepository = new DriverAssignmentRepository();
 private DriverAssignmentService assignments;
 private final JComboBox<Integer> orderIds = new JComboBox<>();
 private final JComboBox<OrderStatus> statuses = new JComboBox<>(OrderStatus.values());
 private final JComboBox<String> driverStrategy = new JComboBox<>(new String[]{"Nearest Driver — الأقرب","Fastest Driver — الأسرع"});
 private final JComboBox<String> pricing = new JComboBox<>(new String[]{"Normal","Peak Hour","Express","Promotional"});
 private final JTextField distance = new JTextField("5",8);
 private final com.smartfood.domain.DeliveryPricingConfig pricingConfig = com.smartfood.domain.DeliveryPricingConfig.load();
 private final JLabel result = new JLabel("اختاري عملية من الخيارات أعلاه");
 public OperationsUI(User user){
  this(user, new CashPaymentService());
 }

 /** Constructor for dependency injection and Mockito-based tests. */
 public OperationsUI(User user, PaymentService paymentService){
  if(user==null||user.getRole()!=UserRole.MANAGER)throw new SecurityException("لوحة العمليات مخصصة للمدير فقط");
  manager=user;
  paymentProcessingService=new PaymentProcessingService(Objects.requireNonNull(paymentService, "paymentService"));
  setTitle("Smart Food | لوحة المدير والعمليات الذكية");setSize(1100,880);setMinimumSize(new Dimension(900,740));setLocationRelativeTo(null);setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
  reloadDrivers(); build();
 }
 private void reloadDrivers(){assignments=new DriverAssignmentService(driverRepository.findAll(),notifications);}
 private void build(){
  JPanel root=new JPanel(new BorderLayout(15,15));root.setBackground(UiStyle.CREAM);root.setBorder(new EmptyBorder(22,26,22,26));
  JLabel heading=new JLabel("لوحة المدير | الطلبات والسائقون والإشعارات");heading.setFont(UiStyle.TITLE);heading.setForeground(UiStyle.ORANGE_DARK);root.add(heading,BorderLayout.NORTH);
  JPanel content=new JPanel(new GridLayout(0,2,14,14));content.setOpaque(false);
  content.add(card("إدارة حالة الطلب","حددي الطلب والحالة التالية المسموحة",orderIds,statuses,UiStyle.button("تحديث الحالة",true),e->changeStatus()));
  content.add(card("تعيين السائق","النظام يختار من السائقين المتفرغين فقط",driverStrategy,null,UiStyle.button("تعيين سائق للطلب",true),e->assignDriver()));
  JPanel driverCard=panel();driverCard.add(label("إدارة السائقين"));driverCard.add(new JLabel("عرض حالات AVAILABLE / BUSY وإضافة سائقين جدد"));JButton manage=UiStyle.button("إدارة السائقين وحالاتهم",true);manage.addActionListener(e->{DriverManagementUI ui=new DriverManagementUI(manager,driverRepository,assignmentRepository);ui.addWindowListener(new java.awt.event.WindowAdapter(){@Override public void windowClosed(java.awt.event.WindowEvent ev){reloadDrivers();}});ui.setVisible(true);});driverCard.add(manage);JButton refresh=UiStyle.button("تحديث الطلبات والسائقين",false);refresh.addActionListener(e->{refreshOrders();reloadDrivers();result.setText("تم تحديث القوائم من الملفات المحفوظة");});driverCard.add(refresh);content.add(driverCard);
  JPanel priceCard=panel();priceCard.add(label("حساب رسوم التوصيل (شيكل)"));priceCard.add(pricing);priceCard.add(new JLabel("المسافة بالكيلومتر"));priceCard.add(distance);JButton calc=UiStyle.button("احسب الرسوم",true);calc.addActionListener(e->calculatePrice());priceCard.add(calc);content.add(priceCard);
  JPanel paymentCard=panel();paymentCard.add(label("الدفع النقدي"));paymentCard.add(new JLabel("حددي الطلب من قائمة إدارة الحالة أولاً"));JButton pay=UiStyle.button("تسجيل الدفع النقدي",true);pay.addActionListener(e->payCash());paymentCard.add(pay);content.add(paymentCard);
  JPanel configCard=panel();configCard.add(label("قواعد ورسوم أنواع الطلبات (شيكل)"));
  JTextField base=new JTextField(Double.toString(pricingConfig.getBaseFee()));JTextField perKm=new JTextField(Double.toString(pricingConfig.getPerKmFee()));JTextField express=new JTextField(Double.toString(pricingConfig.getExpressSurcharge()));JTextField scheduled=new JTextField(Double.toString(pricingConfig.getScheduledSurcharge()));
  configCard.add(new JLabel("رسوم أساسية"));configCard.add(base);configCard.add(new JLabel("رسوم لكل كيلومتر"));configCard.add(perKm);configCard.add(new JLabel("إضافة Express"));configCard.add(express);configCard.add(new JLabel("إضافة Scheduled"));configCard.add(scheduled);
  JButton savePricing=UiStyle.button("حفظ قواعد الرسوم",true);savePricing.addActionListener(e->{try{pricingConfig.setBaseFee(Double.parseDouble(base.getText().trim()));pricingConfig.setPerKmFee(Double.parseDouble(perKm.getText().trim()));pricingConfig.setExpressSurcharge(Double.parseDouble(express.getText().trim()));pricingConfig.setScheduledSurcharge(Double.parseDouble(scheduled.getText().trim()));pricingConfig.save();new InAppNotificationService().notifyAllCustomers("تحديث رسوم التوصيل", "عدّل المدير رسوم التوصيل. ستظهر الرسوم الجديدة عند إنشاء الطلبات القادمة.");result.setText("تم حفظ قواعد الرسوم الجديدة وإرسال إشعار للعملاء");}catch(Exception ex){result.setText("تعذر حفظ الرسوم: "+ex.getMessage());}});configCard.add(savePricing);content.add(configCard);
  root.add(content,BorderLayout.CENTER);result.setFont(UiStyle.MEDIUM);result.setForeground(UiStyle.INK);root.add(result,BorderLayout.SOUTH);UiStyle.rtl(root);setContentPane(root);refreshOrders();
 }
 private JPanel panel(){JPanel p=new JPanel(new GridLayout(0,1,7,7));p.setBackground(Color.WHITE);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(245,211,184)),new EmptyBorder(14,14,14,14)));return p;}
 private JLabel label(String text){JLabel l=new JLabel(text);l.setFont(UiStyle.MEDIUM);l.setForeground(UiStyle.ORANGE_DARK);return l;}
 private JPanel card(String title,String desc,JComboBox<?> first,JComboBox<?> second,JButton button,java.awt.event.ActionListener action){JPanel p=panel();p.add(label(title));p.add(new JLabel(desc));p.add(first);if(second!=null)p.add(second);button.addActionListener(action);p.add(button);return p;}
 private void refreshOrders(){orderIds.removeAllItems();for(Order o:orders.findAll())orderIds.addItem(o.getId());}
 private Order selectedOrder(){Object id=orderIds.getSelectedItem();if(id==null)return null;return orders.findById((Integer)id).orElse(null);}
 private void changeStatus(){try{Order o=selectedOrder();if(o==null)throw new IllegalStateException("لا يوجد طلب محفوظ");OrderStatus before=o.getStatus();OrderStatus next=(OrderStatus)statuses.getSelectedItem();new OrderLifecycleService(notifications).changeStatus(o,next);orders.save(o);if(next==OrderStatus.DELIVERED)releaseDriver(o.getId());result.setText("تم تحديث الطلب #"+o.getId()+" إلى "+o.getStatus()+(next==OrderStatus.DELIVERED?"، وتم تحرير السائق":""));}catch(Exception ex){result.setText("تعذّر التحديث: "+ex.getMessage());}}
 private void assignDriver(){try{Order o=selectedOrder();if(o==null)throw new IllegalStateException("لا يوجد طلب محفوظ");if(o.getStatus()==OrderStatus.CANCELLED||o.getStatus()==OrderStatus.DELIVERED)throw new IllegalStateException("لا يمكن تعيين سائق لطلب ملغي أو مكتمل");if(assignmentRepository.isAssigned(o.getId()))throw new IllegalStateException("هذا الطلب مسند لسائق مسبقاً. لا يمكن إسناده مرتين.");double km=o.getDeliveryDistanceKm();DriverSelectionStrategy strategy=(o.getOrderType()==OrderType.EXPRESS)?new FastestDriverStrategy():(driverStrategy.getSelectedIndex()==0?new NearestDriverStrategy():new FastestDriverStrategy());Driver d=assignments.assign(o,km,strategy);driverRepository.saveAll(assignments.getDrivers());assignmentRepository.assign(o.getId(),d.getId());notifications.notifyCustomer(o,"تم تعيين سائق لطلبك: "+d.getName());appendLog("assignments.log","order="+o.getId()+",driver="+d.getId()+",name="+d.getName());result.setText("تم تعيين "+d.getName()+" للطلب #"+o.getId()+"؛ حالة السائق الآن BUSY");}catch(Exception ex){result.setText("تعذّر التعيين: "+ex.getMessage());}}
 private void releaseDriver(int orderId){Optional<String> id=assignmentRepository.findDriverId(orderId);if(id.isEmpty())return;List<Driver> all=driverRepository.findAll();for(Driver d:all)if(d.getId().equals(id.get()))d.setStatus(DriverStatus.AVAILABLE);driverRepository.saveAll(all);assignmentRepository.remove(orderId);reloadDrivers();}
 private void calculatePrice(){try{double km=Double.parseDouble(distance.getText().trim());DeliveryPricingStrategy s=pricingStrategy();Order o=selectedOrder();double fee=o==null?s.calculate(km):o.getDeliveryFee();result.setText(o==null?String.format("رسوم التوصيل: %.2f شيكل",fee):String.format("نوع الطلب: %s | رسوم التوصيل: %.2f | الإجمالي النهائي للطلب #%d: %.2f شيكل",o.getOrderType(),fee,o.getId(),o.getGrandTotal()));}catch(Exception ex){result.setText("أدخلي مسافة صحيحة");}}
 private DeliveryPricingStrategy pricingStrategy(){switch(pricing.getSelectedIndex()){case 1:return new PeakHourPricingStrategy();case 2:return new ExpressPricingStrategy();case 3:return new PromotionalPricingStrategy();default:return new NormalPricingStrategy();}}
 private void payCash(){try{Order o=selectedOrder();if(o==null)throw new IllegalStateException("لا يوجد طلب محفوظ");double fee=o.getDeliveryFee();Payment p=paymentProcessingService.processCash(o.getId(),o.getGrandTotal());appendLog("payments.log","order="+p.getOrderId()+",amount="+p.getAmount()+",method="+p.getMethod()+",status="+p.getStatus());result.setText("تم تسجيل الدفع النقدي للطلب #"+o.getId()+" | "+p.getAmount()+" شيكل");}catch(Exception ex){result.setText("فشل الدفع: "+ex.getMessage());}}
 private void appendLog(String name,String line){try{Files.createDirectories(Path.of("data"));Files.writeString(Path.of("data",name),line+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);}catch(Exception ex){throw new IllegalStateException("تعذر حفظ سجل العملية: "+ex.getMessage(),ex);}}
}
