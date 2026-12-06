package sic;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    private static Machine machine = new Machine();

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length == 0) {
            System.err.println("Uporaba: java sic.Main [-r] program.obj");
            System.err.println("  -r  samo poženi program (brez ukazne vrstice)");
            return;
        }

        boolean runOnly = args[0].equals("-r");
        String file = runOnly ? args[1] : args[0];
        if (!load(file)) {
            return;
        }

        if (runOnly) {
            // način brez ukazne vrstice: poženi in počakaj, da se konča
            machine.start();
            while (machine.isRunning()) {
                Thread.sleep(10);
            }
            return;
        }

        repl();
    }

    private static boolean load(String file) {
        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            return machine.loadSection(r);
        } catch (IOException e) {
            System.err.println("Ne morem odpreti " + file + ": " + e.getMessage());
            return false;
        }
    }

    // ukazna vrstica: bere ukaze, dokler uporabnik ne vpiše quit
    private static void repl() throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        System.err.println("Vpiši 'help' za seznam ukazov.");

        while (true) {
            System.err.print("> ");
            String line = in.readLine();
            if (line == null) {                      // konec vhoda (Ctrl+Z / Ctrl+D)
                break;
            }
            String[] cmd = line.trim().split("\\s+");

            try {
                switch (cmd[0]) {
                    case "":
                        break;

                    case "s":
                    case "step": {
                        int n = cmd.length > 1 ? Integer.parseInt(cmd[1]) : 1;
                        for (int i = 0; i < n && !machine.isHalted(); i++)
                            machine.step();
                        printRegs();
                        break;
                    }

                    case "r":
                    case "run":
                    case "start":
                        machine.start();
                        break;

                    case "stop":
                        machine.stop();
                        printRegs();
                        break;

                    case "regs":
                        printRegs();
                        break;

                    case "mem": {
                        int addr = Integer.parseInt(cmd[1], 16);
                        int count = cmd.length > 2 ? Integer.parseInt(cmd[2]) : 16;
                        printMem(addr, count);
                        break;
                    }

                    case "speed":
                        if (cmd.length > 1) {
                            machine.setSpeed(Integer.parseInt(cmd[1]));
                        }
                        System.err.println("Hitrost: " + machine.getSpeed() + " kHz");
                        break;

                    case "load":
                        machine.stop();
                        load(cmd[1]);
                        break;

                    case "help":
                        printHelp();
                        break;

                    case "q":
                    case "quit":
                        machine.stop();
                        return;

                    default:
                        System.err.println("Neznan ukaz: " + cmd[0] + " (vpiši 'help')");
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.err.println("Napačni argumenti (vpiši 'help')");
            }
        }
        machine.stop();
    }

    private static void printRegs() {
        System.err.printf("A =%06X (%d)  X=%06X (%d)  L=%06X%n",
            machine.getA() & 0xFFFFFF, machine.getA(),
            machine.getX() & 0xFFFFFF, machine.getX(),
            machine.getL() & 0xFFFFFF
        );
        System.err.printf("B =%06X  S=%06X (%d)  T=%06X (%d)  F=%s%n",
            machine.getB() & 0xFFFFFF,
            machine.getS() & 0xFFFFFF, machine.getS(),
            machine.getT() & 0xFFFFFF, machine.getT(),
            machine.getF()
        );
        int sw = machine.getSW();
        String cc = sw == Machine.CC_LT ? "<" : sw == Machine.CC_EQ ? "=" : sw == Machine.CC_GT ? ">" : "?";
        System.err.printf("PC=%06X  SW=%06X (CC %s)%s%n",
            machine.getPC(), sw, cc,
            machine.isHalted() ? "  [ustavljen]" : machine.isRunning() ? "  [teče]" : ""
        );
    }

    // izpiše pomnilnik: 16 bajtov v vrstici, šestnajstiško
    private static void printMem(int addr, int count) {
        for (int i = 0; i < count; i++) {
            if (i % 16 == 0) {
                System.err.printf("%s%06X: ", i == 0 ? "" : "\n", addr + i);
            }
            System.err.printf("%02X ", machine.getByte(addr + i));
        }
        System.err.println();
    }

    private static void printHelp() {
        System.err.println("  step [n]        izvedi en ukaz (ali n ukazov) in izpiši registre (kratko: s)");
        System.err.println("  run             samodejno izvajanje (kratko: r)");
        System.err.println("  stop            ustavi samodejno izvajanje");
        System.err.println("  regs            izpiši registre");
        System.err.println("  mem naslov [n]  izpiši n bajtov pomnilnika od naslova (šestnajstiško)");
        System.err.println("  speed [kHz]     izpiši ali nastavi hitrost");
        System.err.println("  load datoteka   naloži nov program (.obj)");
        System.err.println("  quit            izhod (kratko: q)");
    }
}