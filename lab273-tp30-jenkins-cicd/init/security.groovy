import jenkins.model.Jenkins
import jenkins.model.JenkinsLocationConfiguration
import hudson.security.HudsonPrivateSecurityRealm
import hudson.security.FullControlOnceLoggedInAuthorizationStrategy
import java.util.logging.Logger

def instance = Jenkins.get()

def location = instance.getExtensionList(JenkinsLocationConfiguration.class)[0]
location.setUrl(System.getenv('JENKINS_URL') ?: 'http://localhost:8080/')
location.save()

// Le mot de passe provient de l environnement : aucun secret dans le depot
def password = System.getenv('JENKINS_ADMIN_PASSWORD')
if (password == null) {
    Logger.getLogger('init-security').warning('JENKINS_ADMIN_PASSWORD absent')
    return
}

def realm = new HudsonPrivateSecurityRealm(false)
if (realm.getUser('admin') == null) {
    realm.createAccount('admin', password)
}
instance.setSecurityRealm(realm)
instance.setAuthorizationStrategy(new FullControlOnceLoggedInAuthorizationStrategy())
instance.save()
Logger.getLogger('init-security').info('URL et compte admin configures')