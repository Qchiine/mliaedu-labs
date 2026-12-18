import jenkins.model.Jenkins
import jenkins.security.ApiTokenProperty
import java.util.logging.Logger

def instance = Jenkins.get()
def user = instance.getSecurityRealm().getUser('admin')
def prop = user.getProperty(ApiTokenProperty.class)
def token = prop.tokenStore.generateNewToken('tp30-automation')
user.save()
new File('/var/jenkins_home/tp30-token.txt').text = token.plainValue
Logger.getLogger('init-token').info('jeton API genere pour admin')