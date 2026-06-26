package org.example.karaoke;

import lombok.RequiredArgsConstructor;
import org.example.karaoke.service.AuthService;
import org.example.karaoke.service.BookingService;
import org.example.karaoke.service.PartyNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.beans.beancontext.BeanContext;
import java.text.Annotation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class KaraokeApplication {
    public static void main(String[] args) {
        SpringApplication.run(KaraokeApplication.class, args);
//        ApplicationContext ctx = new AnnotationConfigApplicationContext();
//        ctx.getBean(AnnotationConfigApplicationContext.class);
//        ctx.getBean(BookingService.class);
    }
}

//
//@Component
//class A{
//    @Autowired
//    public B b;
//    List<String> lst = new ArrayList<>();
//    public Map<Integer,List<String>> m(List<String> str){
//        Map<Integer,List<String>> mapp = new HashMap<>();
//        for (String s: str){
//            if ()
//            mapp.put(spl(s).toArray().length, spl(s));
//        }
//    }
//    public List<String> spl(String s){
//        return List.of(s.toUpperCase().split(" "));
//    }
//    public boolean checkInt(String s){
//
//    }
//}
//
////строки по словам
////привести к верхнему регистру
////убрать всё, что начинается с цифр и возвращаем из метода все слова, разложенные по длинам
////функц программирование
//
//@Lazy
//@Component
//class B{
//    @Autowired
//    public A a;
//}

