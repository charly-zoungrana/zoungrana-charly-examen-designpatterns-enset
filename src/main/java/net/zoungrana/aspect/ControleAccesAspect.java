package net.zoungrana.aspect;

import net.zoungrana.securite.SecuriteContext;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;


@Aspect
public class ControleAccesAspect {
    @Before("execution(public void net.zoungrana.modele.Expedition.expedier()) || "
            + "execution(public void net.zoungrana.modele.Expedition.confirmerLivraison())")
    public void controlerAcces(JoinPoint appel) {
        if (!SecuriteContext.estAgent()) {
            String role = String.valueOf(SecuriteContext.getRoleCourant());
            System.out.printf("[SECURITE] REFUS | role=%s | operation=%s%n",
                    role, appel.getSignature().getName());
            throw new SecurityException("Seul un utilisateur avec le rôle AGENT peut effectuer cette opération");
        }
        System.out.printf("[SECURITE] AUTORISE | role=AGENT | operation=%s%n",
                appel.getSignature().getName());
    }
}
