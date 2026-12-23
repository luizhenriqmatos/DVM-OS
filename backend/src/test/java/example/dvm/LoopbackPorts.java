package example.dvm;

import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.model.Ports;
import org.testcontainers.core.CreateContainerCmdModifier;

/** Restrict dynamic ports for all test containers, including Ryuk. */
public final class LoopbackPorts implements CreateContainerCmdModifier {
    @Override
    public CreateContainerCmd modify(CreateContainerCmd command) {
        var ports = new Ports();
        if (command.getExposedPorts() != null) {
            for (var port : command.getExposedPorts()) {
                ports.bind(port, Ports.Binding.bindIp("127.0.0.1"));
            }
        }
        command.getHostConfig().withPublishAllPorts(false).withPortBindings(ports);
        return command;
    }
}
