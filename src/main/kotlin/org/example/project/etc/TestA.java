package org.example.project.etc;

import com.dkn.jvm.server.process.ProcessResult;
import jakarta.validation.constraints.NotBlank;
import org.buildobjects.process.ProcBuilder;
import org.buildobjects.process.ProcResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;

public class TestA {

    public static class MyMainmdResult {

        private Set<@ValidPart String> parts = new HashSet<String>();
        @NotBlank
        String version;

        @NotBlank
        String url;

        String title;
    }

    public static void testaa() throws Exception, ExecutionException, InterruptedException, TimeoutException {

        boolean isWindows = false;
        String homeDirectory = "/mnt/f";
        Process process;
        ExecutorService executorService = Executors.newFixedThreadPool(3);
        if (isWindows) {
            process = Runtime.getRuntime()
                    .exec(String.format("cmd.exe /c dir %s", homeDirectory));
        } else {
            process = Runtime.getRuntime()
                    .exec(String.format("/bin/sh -c ls %s", homeDirectory));
        }
        StreamGobbler streamGobbler =
                new StreamGobbler(process.getInputStream(), System.out::println);
        Future<?> future = executorService.submit(streamGobbler);

        int exitCode = process.waitFor();

//        assertDoesNotThrow(() -> future.get(10, TimeUnit.SECONDS));

        future.get(10, TimeUnit.SECONDS);
        assert (0 == exitCode);
//        assertEquals(0, exitCode);

        executorService.shutdown();

        System.out.println("ALL OK");

    }

    public static void testbbb() {
        final ProcBuilder echoBuilder = new ProcBuilder("echo")
                .withArgs("Hello World!");

//        assertEquals("echo 'Hello World!'", echoBuilder.getProcString());

        ProcResult result = echoBuilder.run();

        System.out.println(result.getOutputString());
        assert (result.getOutputString().contains("Hello"));

//        assertEquals("Hello World!\n", result.getOutputString());
    }

    @NotNull

    public ProcessResult run_process_b(@NotNull String cmd, boolean verbose, @Nullable String encoding) {

        throw new RuntimeException("abc");
    }
}
