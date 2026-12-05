package homework.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.FileAppender;

import java.io.File;

/**
 * Файловый аппендер, который создаёт каталог лога, если его ещё нет.
 */
public class DirectoryFileAppender extends FileAppender<ILoggingEvent> {

    @Override
    public void start() {
        String path = getFile();
        if (path != null) {
            File parent = new File(path).getAbsoluteFile().getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.exists()) {
                addError("Не удалось создать каталог лога " + parent);
            }
        }
        super.start();
    }
}
