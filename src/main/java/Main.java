import java.util.Scanner;
import java.io.File;
import java.util.Set;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.StandardOpenOption;

public class Main {
    static class Job {
        int jobNumber;
        Process process;
        String command;

        Job(int jobNumber, Process process, String command) {
            this.jobNumber = jobNumber;
            this.process = process;
            this.command = command;
        }
    }

    public static void reapJobs(List<Job> jobs) {

        List<Job> finishedJobs = new ArrayList<>();

        for (int i = 0; i < jobs.size(); i++) {

            Job job = jobs.get(i);

            String marker = " ";

            if (i == jobs.size() - 1) {
                marker = "+";
            } else if (i == jobs.size() - 2) {
                marker = "-";
            }

            if (!job.process.isAlive()) {

                String cmd = job.command;

                if (cmd.endsWith(" &")) {
                    cmd = cmd.substring(0, cmd.length() - 2);
                }

                System.out.printf(
                        "[%d]%s  Done                    %s%n",
                        job.jobNumber,
                        marker,
                        cmd);

                finishedJobs.add(job);
            }
        }

        jobs.removeAll(finishedJobs);
    }

    public static int getNextJobNumber(List<Job> jobs) {

        if (jobs.isEmpty()) {
            return 1;
        }

        int maxJobNumber = 0;

        for (Job job : jobs) {
            maxJobNumber = Math.max(maxJobNumber, job.jobNumber);
        }

        return maxJobNumber + 1;
    }

    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        Scanner sc = new Scanner(System.in);
        Set<String> builtins = Set.of(
                "echo", "exit", "type", "pwd", "cd", "jobs");
        Path currentDirectory = Paths.get(System.getProperty("user.dir"));
        List<Job> jobs = new ArrayList<>();

        while (true) {
            reapJobs(jobs);
            System.out.print("$ ");
            String input = sc.nextLine();
            if (input.contains("|")) {
                executePipeline(input, currentDirectory, builtins);
                continue;
            }
            List<String> tokens = parseCommand(input);

            boolean background = false;
            if (!tokens.isEmpty() && tokens.get(tokens.size() - 1).equals("&")) {
                background = true;
                tokens.remove(tokens.size() - 1);
            }
            String stdoutFile = null;
            String stderrFile = null;
            boolean appendStdout = false;
            boolean appendStderr = false;
            for (int i = 0; i < tokens.size(); i++) {
                String token = tokens.get(i);

                if (i + 1 >= tokens.size()) {
                    continue;
                }

                if (token.equals(">") || token.equals("1>")) {
                    stdoutFile = tokens.get(i + 1);
                    appendStdout = false;

                    tokens = new ArrayList<>(tokens.subList(0, i));
                    break;
                }

                if (token.equals(">>") || token.equals("1>>")) {
                    stdoutFile = tokens.get(i + 1);
                    appendStdout = true;

                    tokens = new ArrayList<>(tokens.subList(0, i));
                    break;
                }

                if (token.equals("2>")) {
                    stderrFile = tokens.get(i + 1);
                    appendStderr = false;

                    tokens = new ArrayList<>(tokens.subList(0, i));
                    break;
                }

                if (token.equals("2>>")) {
                    stderrFile = tokens.get(i + 1);
                    appendStderr = true;

                    tokens = new ArrayList<>(tokens.subList(0, i));
                    break;
                }
            }

            if (tokens.isEmpty()) {
                continue;
            }
            if (stderrFile != null && !appendStderr) {
                Files.writeString(
                        currentDirectory.resolve(stderrFile),
                        "");
            }
            String command = tokens.get(0);
            // String home = System.getenv("HOME");

            // exit builtin
            if (command.equals("exit")) {
                break;
            }
            // jobs
            else if (command.equals("jobs")) {

                List<Job> finishedJobs = new ArrayList<>();

                for (int i = 0; i < jobs.size(); i++) {

                    Job job = jobs.get(i);

                    String marker = " ";

                    if (i == jobs.size() - 1) {
                        marker = "+";
                    } else if (i == jobs.size() - 2) {
                        marker = "-";
                    }

                    if (job.process.isAlive()) {

                        System.out.printf(
                                "[%d]%s  Running                 %s%n",
                                job.jobNumber,
                                marker,
                                job.command);

                    } else {

                        String cmd = job.command;

                        if (cmd.endsWith(" &")) {
                            cmd = cmd.substring(0, cmd.length() - 2);
                        }

                        System.out.printf(
                                "[%d]%s  Done                    %s%n",
                                job.jobNumber,
                                marker,
                                cmd);

                        finishedJobs.add(job);
                    }
                }

                jobs.removeAll(finishedJobs);
            }
            // echo builtin
            else if (command.equals("echo")) {
                StringBuilder output = new StringBuilder();
                for (int i = 1; i < tokens.size(); i++) {
                    if (i > 1) {
                        output.append(" ");
                    }
                    output.append(tokens.get(i));
                }

                if (stdoutFile != null) {

                    if (appendStdout) {
                        Files.writeString(
                                currentDirectory.resolve(stdoutFile),
                                output.toString() + System.lineSeparator(),
                                java.nio.file.StandardOpenOption.CREATE,
                                java.nio.file.StandardOpenOption.APPEND);
                    } else {
                        Files.writeString(
                                currentDirectory.resolve(stdoutFile),
                                output.toString() + System.lineSeparator());
                    }

                } else {
                    System.out.println(output);
                }
            }
            // type builtin
            else if (command.equals("type")) {
                String target = tokens.get(1);
                String result = null;

                // check builtin first
                if (builtins.contains(target)) {
                    result = target + " is a shell builtin";
                } else {

                    // Search PATH
                    String pathEnv = System.getenv("PATH");
                    String[] directories = pathEnv.split(File.pathSeparator);

                    boolean found = false;

                    for (String directory : directories) {
                        File file = new File(directory, target);

                        if (file.exists() && file.canExecute()) {
                            result = target + " is " + file.getAbsolutePath();
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        result = target + ": not found";
                    }
                }

                if (stdoutFile != null) {

                    if (appendStdout) {
                        Files.writeString(
                                currentDirectory.resolve(stdoutFile),
                                result + System.lineSeparator(),
                                java.nio.file.StandardOpenOption.CREATE,
                                java.nio.file.StandardOpenOption.APPEND);
                    } else {
                        Files.writeString(
                                currentDirectory.resolve(stdoutFile),
                                result + System.lineSeparator());
                    }

                } else {
                    System.out.println(result);
                }
            }

            // pwd command
            else if (command.equals("pwd")) {
                String output = currentDirectory.toAbsolutePath().toString();

                if (stdoutFile != null) {

                    if (appendStdout) {
                        Files.writeString(
                                currentDirectory.resolve(stdoutFile),
                                output + System.lineSeparator(),
                                java.nio.file.StandardOpenOption.CREATE,
                                java.nio.file.StandardOpenOption.APPEND);
                    } else {
                        Files.writeString(
                                currentDirectory.resolve(stdoutFile),
                                output + System.lineSeparator());
                    }

                } else {
                    System.out.println(output);
                }
            }
            // cd command
            else if (command.equals("cd")) {
                String target = tokens.get(1);
                Path newPath;

                if (target.equals("~")) {
                    newPath = Paths.get(System.getenv("HOME"));
                } else if (Paths.get(target).isAbsolute()) {
                    newPath = Paths.get(target);
                } else {
                    newPath = currentDirectory.resolve(target);
                }
                newPath = newPath.normalize();

                if (Files.isDirectory(newPath)) {
                    currentDirectory = newPath.toAbsolutePath().normalize();
                } else {
                    System.out.println("cd: " + target + ": No such file or directory");
                }
            }

            // unknown command
            else {
                // System.out.println(input + ": command not found");
                String pathEnv = System.getenv("PATH");
                String[] directories = pathEnv.split(File.pathSeparator);

                boolean found = false;
                for (String directory : directories) {
                    File file = new File(directory, command);
                    if (file.exists() && file.canExecute()) {
                        found = true;

                        ProcessBuilder pb = new ProcessBuilder(tokens);
                        // Run from the directory where the executable was found
                        pb.directory(currentDirectory.toFile());

                        if (stdoutFile != null) {

                            File outFile = currentDirectory.resolve(stdoutFile).toFile();

                            if (appendStdout) {
                                pb.redirectOutput(
                                        ProcessBuilder.Redirect.appendTo(outFile));
                            } else {
                                pb.redirectOutput(outFile);
                            }
                        }

                        if (stderrFile != null) {

                            File errFile = currentDirectory.resolve(stderrFile).toFile();

                            if (appendStderr) {
                                pb.redirectError(
                                        ProcessBuilder.Redirect.appendTo(errFile));
                            } else {
                                pb.redirectError(errFile);
                            }
                        }
                        if (background) {

                            if (stdoutFile == null) {
                                pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
                            }

                            if (stderrFile == null) {
                                pb.redirectError(ProcessBuilder.Redirect.INHERIT);
                            }
                        }
                        // child process uses same terminal
                        Process process = pb.start();

                        if (background) {

                            int jobNumber = getNextJobNumber(jobs);

                            jobs.add(
                                    new Job(
                                            jobNumber,
                                            process,
                                            input));

                            System.out.println("[" + jobNumber + "] " + process.pid());

                        } else {
                            if (stdoutFile == null) {
                                process.getInputStream().transferTo(System.out);
                            }

                            if (stderrFile == null) {
                                process.getErrorStream().transferTo(System.err);
                            }
                            // wait until process finishes
                            process.waitFor();
                        }
                        break;
                    }
                }
                if (!found) {
                    System.out.println(command + ": command not found");
                }

            }
        }
    }

    public static void executePipeline(
            String input,
            Path currentDirectory,
            Set<String> builtins) throws Exception {

        String[] parts = input.split("\\|");

        List<List<String>> commands = new ArrayList<>();

        for (String part : parts) {
            commands.add(parseCommand(part.trim()));
        }

        List<String> firstCommand = commands.get(0);
        List<String> lastCommand = commands.get(commands.size() - 1);

        boolean leftBuiltin = builtins.contains(firstCommand.get(0));

        boolean rightBuiltin = builtins.contains(lastCommand.get(0));

        // Builtin -> External
        if (leftBuiltin && !rightBuiltin) {

            String output = executeBuiltinForPipeline(
                    firstCommand,
                    builtins);

            ProcessBuilder pb = new ProcessBuilder(lastCommand);

            pb.directory(currentDirectory.toFile());

            Process process = pb.start();

            process.getOutputStream()
                    .write(output.getBytes());

            process.getOutputStream().close();

            process.getInputStream()
                    .transferTo(System.out);

            process.getErrorStream()
                    .transferTo(System.err);

            process.waitFor();

            return;
        }

        // External -> Builtin
        if (!leftBuiltin && rightBuiltin) {
            String output = executeBuiltinForPipeline(
                    lastCommand,
                    builtins);

            System.out.print(output);

            return;
        }

        // External -> External
        List<ProcessBuilder> builders = new ArrayList<>();

        for (List<String> cmd : commands) {

            ProcessBuilder pb = new ProcessBuilder(cmd);

            pb.directory(currentDirectory.toFile());

            builders.add(pb);
        }

        List<Process> processes = ProcessBuilder.startPipeline(
                builders);

        Process last = processes.get(processes.size() - 1);

        last.getInputStream()
                .transferTo(System.out);

        last.getErrorStream()
                .transferTo(System.err);

        for (Process p : processes) {
            p.waitFor();
        }
    }

    public static String executeBuiltinForPipeline(
            List<String> tokens,
            Set<String> builtins) {

        String command = tokens.get(0);

        if (command.equals("echo")) {

            StringBuilder sb = new StringBuilder();

            for (int i = 1; i < tokens.size(); i++) {
                if (i > 1)
                    sb.append(" ");
                sb.append(tokens.get(i));
            }

            return sb.toString() + System.lineSeparator();
        }

        if (command.equals("type")) {

            String target = tokens.get(1);

            if (builtins.contains(target)) {
                return target + " is a shell builtin"
                        + System.lineSeparator();
            }

            return target + ": not found"
                    + System.lineSeparator();
        }

        return "";
    }

    public static List<String> parseCommand(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingleQuotes = false;
        boolean inDoubleQuotes = false;
        boolean escaped = false;
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);

            // Handle \" and \\ inside double quotes
            if (inDoubleQuotes && ch == '\\') {
                if (i + 1 < input.length()) {
                    char next = input.charAt(i + 1);

                    if (next == '"' || next == '\\') {
                        current.append(next);
                        i++;
                        continue;
                    }
                }
            }

            // Handle escaped characters (\)
            if (escaped) {
                current.append(ch);
                escaped = false;
                continue;
            }
            if (ch == '\\' && !inSingleQuotes && !inDoubleQuotes) {
                escaped = true;
                continue;
            }

            // Handle single quote parsing ('...')
            if (ch == '\'' && !inDoubleQuotes) {
                inSingleQuotes = !inSingleQuotes;
            }
            // Handle double quote parsing ("...")
            else if (ch == '"' && !inSingleQuotes) {
                inDoubleQuotes = !inDoubleQuotes;
            }
            // Split tokens on whitespace outside quotes
            else if (Character.isWhitespace(ch) && !inSingleQuotes && !inDoubleQuotes) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(ch);
            }
        }

        if (current.length() > 0) {
            tokens.add(current.toString());
        }

        return tokens;

    }
}
