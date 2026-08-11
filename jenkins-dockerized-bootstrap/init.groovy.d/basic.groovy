import jenkins.model.*
import io.jenkins.plugins.casc.ConfigurationAsCode

Thread.start {
    sleep(10000)
    println "--> Loading JCasC Configuration after plugin initialization delay"
    System.setProperty("casc.jenkins.config", "/var/jenkins_home/casc.yaml")
    ConfigurationAsCode.get().configure()
}
