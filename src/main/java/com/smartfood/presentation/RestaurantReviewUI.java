package com.smartfood.presentation;

import com.smartfood.domain.*;
import com.smartfood.persistence.RestaurantReviewRepository;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Customer review form and read-only restaurant review list. */
public final class RestaurantReviewUI {
    private RestaurantReviewUI() {}
    public static void writeReview(Component parent, User customer, Order order, RestaurantReviewRepository repository) {
        if(order.getStatus()!=OrderStatus.DELIVERED) {JOptionPane.showMessageDialog(parent,"بتقدري تقيّمي المطعم بعد تأكيد استلام الطلب فقط.");return;}
        if(repository.hasReviewForOrder(order.getId())) {JOptionPane.showMessageDialog(parent,"تم تقييم هذا الطلب مسبقاً.");return;}
        JComboBox<Integer> rating=new JComboBox<>(new Integer[]{5,4,3,2,1}); JTextArea comment=new JTextArea(5,28);comment.setLineWrap(true);comment.setWrapStyleWord(true);
        JPanel form=new JPanel(new BorderLayout(8,8));form.setBorder(new EmptyBorder(8,8,8,8));JPanel top=new JPanel(new FlowLayout(FlowLayout.RIGHT));top.add(new JLabel("تقييمك من 5 نجوم:"));top.add(rating);form.add(top,BorderLayout.NORTH);form.add(new JScrollPane(comment),BorderLayout.CENTER);
        int result=JOptionPane.showConfirmDialog(parent,form,"تقييم "+UiStyle.arabicRestaurant(order.getRestaurant().getName()),JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);if(result!=JOptionPane.OK_OPTION)return;
        try{int score=(Integer)rating.getSelectedItem();repository.save(new RestaurantReview(order.getId(),order.getRestaurant().getId(),order.getRestaurant().getName(),customer.getUsername(),score,comment.getText(),LocalDateTime.now()));JOptionPane.showMessageDialog(parent,"شكراً! تم حفظ تقييمك بنجاح.");}
        catch(RuntimeException ex){JOptionPane.showMessageDialog(parent,ex.getMessage(),"تعذر حفظ التقييم",JOptionPane.ERROR_MESSAGE);}
    }
    public static void showReviews(Component parent, Restaurant restaurant, RestaurantReviewRepository repository) {
        List<RestaurantReview> reviews=repository.findByRestaurant(restaurant.getId());
        if(reviews.isEmpty()){JOptionPane.showMessageDialog(parent,"لسه ما في تقييمات لهذا المطعم.","تقييمات المطعم",JOptionPane.INFORMATION_MESSAGE);return;}
        StringBuilder text=new StringBuilder("تقييم ").append(UiStyle.arabicRestaurant(restaurant.getName())).append("\nالمتوسط: ").append(String.format("%.1f / 5",repository.averageRating(restaurant.getId()))).append(" (عدد التقييمات: ").append(reviews.size()).append(")\n\n");
        DateTimeFormatter f=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");for(RestaurantReview r:reviews)text.append("★ ").append(r.getRating()).append("/5 — ").append(r.getCustomerUsername()).append(" — ").append(r.getCreatedAt().format(f)).append("\n").append(r.getComment().isBlank()?"(بدون تعليق)":r.getComment()).append("\n------------------------------\n");
        JTextArea area=new JTextArea(text.toString(),18,52);area.setEditable(false);area.setLineWrap(true);area.setWrapStyleWord(true);JOptionPane.showMessageDialog(parent,new JScrollPane(area),"تقييمات المطعم",JOptionPane.INFORMATION_MESSAGE);
    }
}
