import jenkins.model.Jenkins
import hudson.tasks.Maven
import hudson.tasks.Maven.MavenInstallation
import java.util.logging.Logger

def instance = Jenkins.get()
def maven = new MavenInstallation('maven', '/usr/share/maven', null)
instance.getDescriptorByType(Maven.DescriptorImpl.class).setInstallations(maven)
instance.save()
Logger.getLogger('init-maven').info('outil Maven declare')