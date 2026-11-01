package com.smartfood.persistence;

import com.smartfood.domain.RestaurantReview;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Base64;
import java.util.stream.Collectors;

/** File-backed restaurant review repository. One review is allowed per order. */
public class RestaurantReviewRepository {
    private final Path file;
    public RestaurantReviewRepository(){this(Path.of("data", "restaurant-reviews.tsv"));}
    public RestaurantReviewRepository(Path file){this.file=Objects.requireNonNull(file);}
    public synchronized void save(RestaurantReview review){
        List<RestaurantReview> all=readAll();
        if(all.stream().anyMatch(r->r.getOrderId()==review.getOrderId())) throw new IllegalStateException("تم تقييم هذا الطلب مسبقاً");
        all.add(review); writeAll(all);
    }
    public synchronized boolean hasReviewForOrder(int orderId){return readAll().stream().anyMatch(r->r.getOrderId()==orderId);}
    public synchronized List<RestaurantReview> findByRestaurant(int restaurantId){return readAll().stream().filter(r->r.getRestaurantId()==restaurantId).sorted(Comparator.comparing(RestaurantReview::getCreatedAt).reversed()).collect(Collectors.toList());}
    public synchronized double averageRating(int restaurantId){List<RestaurantReview> r=findByRestaurant(restaurantId);return r.isEmpty()?0.0:r.stream().mapToInt(RestaurantReview::getRating).average().orElse(0.0);}
    public synchronized int countForRestaurant(int restaurantId){return (int)readAll().stream().filter(r->r.getRestaurantId()==restaurantId).count();}
    public synchronized List<RestaurantReview> findAll(){return readAll();}
    private List<RestaurantReview> readAll(){
        List<RestaurantReview> out=new ArrayList<>(); if(!Files.exists(file))return out;
        try{for(String line:Files.readAllLines(file,StandardCharsets.UTF_8)){if(line.isBlank())continue;String[] p=line.split("\\t",-1);if(p.length!=8)continue;try{out.add(new RestaurantReview(Integer.parseInt(p[0]),Integer.parseInt(p[1]),dec(p[2]),dec(p[3]),Integer.parseInt(p[4]),dec(p[5]),LocalDateTime.parse(p[6]+"T"+p[7])));}catch(RuntimeException ignored){}}}
        catch(IOException ex){throw new IllegalStateException("تعذرت قراءة تقييمات المطاعم",ex);} return out;
    }
    private void writeAll(List<RestaurantReview> reviews){
        try{Path parent=file.toAbsolutePath().getParent();if(parent!=null)Files.createDirectories(parent);List<String> lines=new ArrayList<>();for(RestaurantReview r:reviews){String[] dt=r.getCreatedAt().toString().split("T",2);lines.add(r.getOrderId()+"\t"+r.getRestaurantId()+"\t"+enc(r.getRestaurantName())+"\t"+enc(r.getCustomerUsername())+"\t"+r.getRating()+"\t"+enc(r.getComment())+"\t"+dt[0]+"\t"+dt[1]);}Files.write(file,lines,StandardCharsets.UTF_8);}
        catch(IOException ex){throw new IllegalStateException("تعذر حفظ تقييمات المطاعم",ex);}
    }
    private static String enc(String s){return Base64.getEncoder().encodeToString((s==null?"":s).getBytes(StandardCharsets.UTF_8));}
    private static String dec(String s){return new String(Base64.getDecoder().decode(s),StandardCharsets.UTF_8);}
}
