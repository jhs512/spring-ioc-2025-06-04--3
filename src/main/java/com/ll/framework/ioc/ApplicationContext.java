package com.ll.framework.ioc;

import com.ll.framework.ioc.annotations.Bean;
import com.ll.framework.ioc.annotations.Component;
import com.ll.framework.ioc.annotations.Configuration;
import com.ll.standard.util.Ut;
import org.reflections.Reflections;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.*;

public class ApplicationContext {
    private final String basePackage;
    private final Map<String, Object> beanMap = new HashMap<>();

    public ApplicationContext(String basePackage) {
        this.basePackage = basePackage;
    }

    public void init() {
        Reflections reflections = new Reflections(basePackage);
        Set<Class<?>> classes = reflections.getTypesAnnotatedWith(Component.class);

        for (Class<?> clazz : classes) {
            System.out.println("클래스: " + clazz.getName());
            if (clazz.isInterface()) continue;

            if (clazz.isAnnotationPresent(Configuration.class)) {
                Method[] methods = clazz.getDeclaredMethods();
                for (Method method : methods) {
                    if (method.isAnnotationPresent(Bean.class)) {
                        System.out.println("메소드: " + method.getName());
                        genBean(clazz, method);
                    }
                }
            }

            String beanName = clazz.getSimpleName();
            if (!beanMap.containsKey(beanName)) {
                beanMap.put(beanName, genBean(clazz));
            }
        }
    }


    public <T> T genBean(String beanName){
        return (T) beanMap.get(Ut.str.Upfirst(beanName));
    }

    public <T> T genBean(Class<T> clazz) {
        String beanName = clazz.getSimpleName();
        if(beanMap.containsKey(beanName)){
            return (T) beanMap.get(beanName);
        }

        Constructor<?> constructor = clazz.getDeclaredConstructors()[0];

        List<Object> params = new ArrayList<>();
        for(Class<?> param : constructor.getParameterTypes()){
            params.add(genBean(param));
        }

        try {
            Object instance = constructor.newInstance(params.toArray());
            beanMap.put(beanName, instance);
            return (T)instance;
        } catch (Exception e) {
            System.out.println("빈 생성 중 문제가 발생했습니다.");
        }
        return null;
    }

    public Object genBean(Class<?> configClass, Method method) {
        String beanName = Ut.str.Upfirst(method.getName());
        List<Object> params = new ArrayList<>();

        for (Class<?> paramType : method.getParameterTypes()) {
            params.add(genBean(paramType));
        }

        try {
            Object configInstance = genBean(configClass);
            Object beanInstance = method.invoke(configInstance, params.toArray());
            beanMap.put(beanName, beanInstance);
            return beanInstance;
        } catch (Exception e) {
            System.out.println("빈 생성 중에 문제가 발생했습니다: " + e.getMessage());
        }
        return null;
    }
}
