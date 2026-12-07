package org.moussaoui.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class JournalisationAspect {

    @Pointcut(
            "execution(* org.moussaoui.model..*.*(..)) || " +
                    "execution(* org.moussaoui.strategy..*.*(..)) || " +
                    "execution(* org.moussaoui.adapter..*.*(..)) || " +
                    "execution(* org.moussaoui.decorator..*.*(..)) || " +
                    "execution(* org.moussaoui.observer..*.*(..)) || " +
                    "execution(* org.moussaoui.security..*.*(..)) || " +
                    "execution(* org.moussaoui.builder..*.*(..)) || " +
                    "execution(* org.moussaoui.singleton..*.*(..))"
    )
    public void methodesModele() {
    }

    @Around("methodesModele()")
    public Object journaliser(
            ProceedingJoinPoint joinPoint) throws Throwable {

        String methode = joinPoint.getSignature()
                .getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();

        try {

            Object resultat = joinPoint.proceed();

            System.out.println(
                    "[LOG] " + methode + " : SUCCES");

            return resultat;

        } catch (Throwable e) {

            System.out.println(
                    "[LOG] " + methode + " : EXCEPTION - "
                            + e.getMessage());

            throw e;
        }
    }
}