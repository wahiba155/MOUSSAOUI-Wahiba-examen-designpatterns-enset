
package org.moussaoui.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.annotation.DeclarePrecedence;

import org.moussaoui.security.ContexteSecurite;
import org.moussaoui.security.Role;
import org.moussaoui.security.Utilisateur;

@Aspect
@DeclarePrecedence(
        "org.moussaoui.aspects.JournalisationAspect, " +
                "org.moussaoui.aspects.SecuriteAspect"
)
public class SecuriteAspect {

    @Pointcut(
            "execution(void org.moussaoui.model.Expedition.expedier())"
                    + " || "
                    + "execution(void org.moussaoui.model.Expedition.confirmerLivraison())"
    )
    public void operationsSensibles() {
    }

    @Before("operationsSensibles()")
    public void controlerAcces(JoinPoint joinPoint) {

        Utilisateur utilisateur =
                ContexteSecurite.getUtilisateur();

        String methode =
                joinPoint.getSignature().getName();

        if (utilisateur == null
                || utilisateur.getRole() != Role.AGENT) {

            System.out.println(
                    "[SECURITE] ACCES REFUSE : "
                            + methode
            );

            throw new SecurityException(
                    "Acces refuse : role AGENT obligatoire"
            );
        }

        System.out.println(
                "[SECURITE] ACCES AUTORISE : "
                        + utilisateur.getNom()
                        + " - " + methode
        );
    }
}
