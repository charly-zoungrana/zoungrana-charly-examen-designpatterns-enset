package net.zoungrana.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;


@Aspect
@DeclarePrecedence("net.zoungrana.aspect.JournalisationAspect, net.zoungrana.aspect.ControleAccesAspect, *")
public class JournalisationAspect {
    @Around("execution(public * net.zoungrana.modele..*(..))")
    public Object journaliser(ProceedingJoinPoint appel) throws Throwable {
        String methode = appel.getSignature().toShortString();
        try {
            Object resultat = appel.proceed();
            System.out.printf("[JOURNAL] %s | SUCCES%n", methode);
            return resultat;
        } catch (Throwable exception) {
            System.out.printf("[JOURNAL] %s | EXCEPTION: %s%n",
                    methode, exception.getClass().getSimpleName());
            throw exception;
        }
    }
}
