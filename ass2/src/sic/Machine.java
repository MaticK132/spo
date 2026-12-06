package sic;

import java.io.IOException;
import java.io.Reader;
import java.util.Timer;
import java.util.TimerTask;

public class Machine {

    // ================= REGISTRI =================

    // indeksi registrov
    public static final int REG_A = 0, REG_X = 1, REG_L = 2, REG_B = 3, REG_S = 4, REG_T = 5, REG_F = 6, REG_PC = 8, REG_SW = 9;

    // vrednosti pogojne kode (CC) v registru SW
    public static final int CC_LT = 0x00, CC_EQ = 0x40, CC_GT = 0x80;

    private int a, x, l, b, s, t, pc, sw;
    private double f;

    // 24-bitno vrednost pretvori v predznačen Javin int (bit 23 je predznak)
    public static int toSigned24(int val) {
        return (val << 8) >> 8;
    }

    public int getA() {
        return a;
    }
    public void setA(int val) {
        a = toSigned24(val);
    }

    public int getX() {
        return x;
    }
    public void setX(int val) {
        x = toSigned24(val);
    }

    public int getL() {
        return l;
    }
    public void setL(int val) {
        l = toSigned24(val);
    }

    public int getB() {
        return b;
    }
    public void setB(int val) {
        b = toSigned24(val);
    }

    public int getS() {
        return s;
    }
    public void setS(int val) {
        s = toSigned24(val);
    }

    public int getT() {
        return t;
    }
    public void setT(int val) {
        t = toSigned24(val);
    }

    public double getF() {
        return f;
    }
    public void setF(double val) {
        f = val;
    }

    public int getPC() {
        return pc;
    }
    public void setPC(int val) {
        pc = val & 0xFFFFFF;
    }

    public int getSW() {
        return sw;
    }
    public void setSW(int val) {
        sw = val & 0xFFFFFF;
    }

    public int getReg(int reg) {
        switch (reg) {
            case REG_A:  return a;
            case REG_X:  return x;
            case REG_L:  return l;
            case REG_B:  return b;
            case REG_S:  return s;
            case REG_T:  return t;
            case REG_F:  return (int) f;
            case REG_PC: return pc;
            case REG_SW: return sw;
            default: throw new IllegalArgumentException("Neveljaven register: " + reg);
        }
    }

    public void setReg(int reg, int val) {
        switch (reg) {
            case REG_A:  setA(val); break;
            case REG_X:  setX(val); break;
            case REG_L:  setL(val); break;
            case REG_B:  setB(val); break;
            case REG_S:  setS(val); break;
            case REG_T:  setT(val); break;
            case REG_F:  setF(val); break;
            case REG_PC: setPC(val); break;
            case REG_SW: setSW(val); break;
            default: throw new IllegalArgumentException("Neveljaven register: " + reg);
        }
    }

    // ================= POMNILNIK =================

    public static final int MAX_ADDRESS = 0xFFFFF;   // 20-bitni naslovi → 1 MB
    private final byte[] memory = new byte[MAX_ADDRESS + 1];

    private void checkAddress(int addr) {
        if (addr < 0 || addr > MAX_ADDRESS) {
            throw new IllegalArgumentException(String.format("Naslov izven pomnilnika: 0x%X", addr));
        }
    }

    public int getByte(int addr) {
        checkAddress(addr);
        return memory[addr] & 0xFF;     // byte je v Javi predznačen, & 0xFF da 0..255
    }

    public void setByte(int addr, int val) {
        checkAddress(addr);
        memory[addr] = (byte) val;      // ohrani le spodnjih 8 bitov
    }

    // beseda = 3 bajti, najpomembnejši je na najnižjem naslovu
    public int getWord(int addr) {
        int val = (getByte(addr) << 16) | (getByte(addr + 1) << 8) | getByte(addr + 2);
        return toSigned24(val);
    }

    public void setWord(int addr, int val) {
        setByte(addr, val >> 16);
        setByte(addr + 1, val >> 8);
        setByte(addr + 2, val);
    }

    // ================= NAPRAVE =================

    private final Device[] devices = new Device[256];

    public Machine() {
        devices[0] = new InputDevice(System.in);
        devices[1] = new OutputDevice(System.out);
        devices[2] = new OutputDevice(System.err);
        for (int i = 3; i < 256; i++) {
            devices[i] = new FileDevice(String.format("%02X.dev", i));
        }
    }

    public Device getDevice(int num) {
        return devices[num & 0xFF];
    }

    public void setDevice(int num, Device device) {
        devices[num & 0xFF] = device;
    }

        // ================= NALAGALNIK =================

    // naloži kontrolno sekcijo (.obj) na naslove iz datoteke in nastavi PC
    public boolean loadSection(Reader r) {
        try {
            // zapis H
            if (r.read() != 'H') {
                System.err.println("Datoteka se ne začne z zapisom H");
                return false;
            }
            Utils.readString(r, 6);      // ime programa v .obj → vedno 6 znakov
            Utils.readWord(r);      // začetni naslov programa
            Utils.readWord(r);      // dolžina programa v bajtih
            Utils.skipLine(r);

            // ostali zapisi do zapisa E
            while (true) {
                int type = r.read();
                switch (type) {
                    case 'T':
                        int addr = Utils.readWord(r);
                        int len = Utils.readByte(r);
                        for (int i = 0; i < len; i++)
                            setByte(addr + i, Utils.readByte(r));
                        Utils.skipLine(r);
                        break;

                    case 'E':
                        setPC(Utils.readWord(r));       // začetni naslov izvajanja programa
                        halted = false;
                        return true;

                    case -1:
                        System.err.println("Manjka zapis E");
                        return false;

                    default:          // M, D, R … absolutni nalagalnik jih ne potrebuje
                        Utils.skipLine(r);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Napaka pri nalaganju: " + e.getMessage());
            return false;
        }
    }

    // ================= OBRAVNAVA TEŽAV =================

    public void notImplemented(String mnemonic) {
        System.err.println("Ukaz ni implementiran: " + mnemonic);
        halted = true;
    }

    public void invalidOpcode(int opcode) {
        System.err.printf("Neveljavna operacijska koda: 0x%02X%n", opcode);
        halted = true;
    }

    public void invalidAddressing() {
        System.err.println("Neveljavno naslavljanje");
        halted = true;
    }

    // ================= IZVAJALNIK =================

    // prebere bajt z naslova v PC in poveča PC
    public int fetch() {
        int val = getByte(pc);
        setPC(pc + 1);
        return val;
    }

    // prebere, dekodira in izvede en ukaz
    /* 
    format 1:  [ oooooooo ]                                             1 bajt
    format 2:  [ oooooooo ][ r1r1 r2r2 ]                                2 bajta
    format 3:  [ oooooo n i ][ x b p e dddd ][ dddddddd ]               12-bitni odmik  (e = 0)
    format 4:  [ oooooo n i ][ x b p e aaaa ][ aaaaaaaa ][ aaaaaaaa ]   20-bitni naslov (e = 1)
    SIC:       [ oooooo 0 0 ][ x aaaaaaa ][ aaaaaaaa ]                  15-bitni naslov
    */

    public void execute() {
        try {
            int opcode = fetch();

            // format 1
            if (Opcode.isFormat1(opcode)) {
                if (!execF1(opcode)) {
                    invalidOpcode(opcode);
                }
                return;
            }

            // format 2
            if (Opcode.isFormat2(opcode)) {
                int operand = fetch();
                if (!execF2(opcode, operand)) {
                    invalidOpcode(opcode);
                }
                return;
            }

            // SIC, format 3 ali format 4
            int ni = opcode & 0x03;     // vrednost zastavic n in i
            int op = opcode & 0xFC;     // čista opcode → brez n in i
            int b2 = fetch();       // drugi bajt
            int b3 = fetch();       // tretji bajt
            int operand;

            if (ni == 0) {
                // stari SIC: bit x + 15-bitni naslov
                operand = ((b2 & 0x7F) << 8) | b3;      // sestavi operand iz vseh a bitov
                if ((b2 & 0x80) != 0) {     //  preveri če x je 1 ali 0
                    operand += getX();
                }
            } else {
                boolean x = (b2 & 0x80) != 0;
                boolean b = (b2 & 0x40) != 0;
                boolean p = (b2 & 0x20) != 0;
                boolean e = (b2 & 0x10) != 0;

                if (e) {
                    // format 4
                    if (b || p) {       // v format 4 sta b in p vedno 0
                        invalidAddressing();
                        return;
                    }
                    operand = ((b2 & 0x0F) << 16) | (b3 << 8) | fetch();        // sestavi operand iz vseh a bitov
                } else {
                    // format 3
                    int disp = ((b2 & 0x0F) << 8) | b3;     // sestavi odmik iz vseh d bitov v format 3
                    if (b && p) {
                        invalidAddressing();        // b in p nista nikoli oba hkrati 1
                        return;
                    } else if (p) {
                        if (disp >= 0x800)  {        // odmik je lahko predznačen (-2048..2047)
                            disp -= 0x1000;
                        }
                        operand = getPC() + disp;   // relativno na PC → operand = PC + odmik
                    } else if (b) {
                        operand = getB() + disp;    // relativno na bazo → operand = B + odmik
                    } else {
                        operand = disp;             // neposredno → operand = odmik
                    }
                }

                if (x) {
                    if (ni != 3) {                  // indeks je dovoljen le pri enostavnem naslavljanju
                        invalidAddressing();
                        return;
                    }
                    operand += getX();
                }
            }

            if (!execSICF3F4(op, ni, operand)) {
                invalidOpcode(op);
            }

        } catch (IllegalArgumentException ex) {
            System.err.println(ex.getMessage());    // npr. naslov izven pomnilnika
            halted = true;
        }
    }

    // ---- pomožne metode za naslavljanje (ni) ----

    // naslov, s katerim ukaz dejansko dela (pri posrednem ga preberemo iz pomnilnika)
    private int resolveAddress(int ni, int operand) {
        if (ni == 2) {                               // posredno (@)
            return getWord(operand) & 0xFFFFF;
        }
        return operand;
    }

    // vrednost operanda (beseda)
    private int loadWord(int ni, int operand) {
        if (ni == 1) {                               // takojšnje (#)
            return operand;
        }
        return getWord(resolveAddress(ni, operand));
    }

    // vrednost operanda (bajt), za LDCH
    private int loadByte(int ni, int operand) {
        if (ni == 1) {
            return operand & 0xFF;
        }
        return getByte(resolveAddress(ni, operand));
    }

    // naslov za shranjevanje (pri takojšnjem naslavljanju ni kam shraniti)
    private int storeAddress(int ni, int operand) {
        if (ni == 1) {
            throw new IllegalArgumentException("Shranjevanje s takojšnjim naslavljanjem ni mogoče");
        }
        return resolveAddress(ni, operand);
    }

    // nastavi pogojno kodo v SW glede na primerjavo a in b
    private void compare(int a, int b) {
        if (a < b) {
            setSW(CC_LT);
        } else if (a == b) {
            setSW(CC_EQ);
        } else {
            setSW(CC_GT);
        }
    }

    private int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Deljenje z 0");
        }
        return a / b;
    }

    // ---- izvajalniki po formatih ----

    public boolean execF1(int opcode) {
        switch (opcode) {
            case Opcode.FIX:
                setA((int) getF());
                return true;   // A ← F (celi del)
            case Opcode.FLOAT: 
                setF(getA());
                return true;   // F ← A
            case Opcode.NORM: case Opcode.SIO: case Opcode.HIO: case Opcode.TIO:
                notImplemented(Opcode.getName(opcode));
                return true;
            default:
                return false;
        }
    }

    public boolean execF2(int opcode, int operand) {
        int r1 = operand >> 4;       // zgornji 4 biti
        int r2 = operand & 0x0F;     // spodnji 4 biti

        switch (opcode) {
            case Opcode.ADDR:  setReg(r2, getReg(r2) + getReg(r1)); return true;
            case Opcode.SUBR:  setReg(r2, getReg(r2) - getReg(r1)); return true;
            case Opcode.MULR:  setReg(r2, getReg(r2) * getReg(r1)); return true;
            case Opcode.DIVR:  setReg(r2, divide(getReg(r2), getReg(r1))); return true;
            case Opcode.COMPR: compare(getReg(r1), getReg(r2)); return true;
            case Opcode.RMO:   setReg(r2, getReg(r1)); return true;
            case Opcode.CLEAR: setReg(r1, 0); return true;

            case Opcode.TIXR:
                setX(getX() + 1);
                compare(getX(), getReg(r1));
                return true;

            case Opcode.SHIFTL: {      // krožni pomik levo za r2 + 1 bitov
                int n = r2 + 1;
                int val = getReg(r1) & 0xFFFFFF;
                setReg(r1, (val << n) | (val >>> (24 - n)));
                return true;
            }
            case Opcode.SHIFTR:        // aritmetični pomik desno (ohrani predznak)
                setReg(r1, getReg(r1) >> (r2 + 1));
                return true;

            case Opcode.SVC:
                notImplemented("SVC");
                return true;

            default:
                return false;
        }
    }

    public boolean execSICF3F4(int opcode, int ni, int operand) {
        switch (opcode) {
            // load
            case Opcode.LDA: setA(loadWord(ni, operand)); return true;
            case Opcode.LDX: setX(loadWord(ni, operand)); return true;
            case Opcode.LDL: setL(loadWord(ni, operand)); return true;
            case Opcode.LDB: setB(loadWord(ni, operand)); return true;
            case Opcode.LDS: setS(loadWord(ni, operand)); return true;
            case Opcode.LDT: setT(loadWord(ni, operand)); return true;
            case Opcode.LDCH:          // zamenja le spodnji bajt A
                setA((getA() & 0xFFFF00) | loadByte(ni, operand));
                return true;

            // store
            case Opcode.STA:  setWord(storeAddress(ni, operand), getA()); return true;
            case Opcode.STX:  setWord(storeAddress(ni, operand), getX()); return true;
            case Opcode.STL:  setWord(storeAddress(ni, operand), getL()); return true;
            case Opcode.STB:  setWord(storeAddress(ni, operand), getB()); return true;
            case Opcode.STS:  setWord(storeAddress(ni, operand), getS()); return true;
            case Opcode.STT:  setWord(storeAddress(ni, operand), getT()); return true;
            case Opcode.STSW: setWord(storeAddress(ni, operand), getSW()); return true;
            case Opcode.STCH: setByte(storeAddress(ni, operand), getA()); return true;

            // aritmetika in bitne operacije
            case Opcode.ADD: setA(getA() + loadWord(ni, operand)); return true;
            case Opcode.SUB: setA(getA() - loadWord(ni, operand)); return true;
            case Opcode.MUL: setA(getA() * loadWord(ni, operand)); return true;
            case Opcode.DIV: setA(divide(getA(), loadWord(ni, operand))); return true;
            case Opcode.AND: setA(getA() & loadWord(ni, operand)); return true;
            case Opcode.OR:  setA(getA() | loadWord(ni, operand)); return true;
            case Opcode.COMP: compare(getA(), loadWord(ni, operand)); return true;
            case Opcode.TIX:
                setX(getX() + 1);
                compare(getX(), loadWord(ni, operand));
                return true;

            // skoki
            case Opcode.J:
                setPC(resolveAddress(ni, operand));
                return true;
            case Opcode.JEQ:
                if (getSW() == CC_EQ) setPC(resolveAddress(ni, operand));
                return true;
            case Opcode.JGT:
                if (getSW() == CC_GT) setPC(resolveAddress(ni, operand));
                return true;
            case Opcode.JLT:
                if (getSW() == CC_LT) setPC(resolveAddress(ni, operand));
                return true;
            case Opcode.JSUB:
                setL(getPC());                         // povratni naslov
                setPC(resolveAddress(ni, operand));
                return true;
            case Opcode.RSUB:
                setPC(getL());
                return true;

            // vhod/izhod (operand je številka naprave)
            case Opcode.TD:                            // pripravljena → CC '<', sicer '='
                setSW(getDevice(loadByte(ni, operand)).test() ? CC_LT : CC_EQ);
                return true;
            case Opcode.RD:                            // prebran bajt gre v spodnji bajt A
                setA((getA() & 0xFFFF00) | (getDevice(loadByte(ni, operand)).read() & 0xFF));
                return true;
            case Opcode.WD:                            // zapiše spodnji bajt A
                getDevice(loadByte(ni, operand)).write((byte) getA());
                return true;

            // plavajoča vejica in sistemski ukazi
            case Opcode.LDF: case Opcode.STF: case Opcode.ADDF: case Opcode.SUBF: case Opcode.MULF: case Opcode.DIVF: case Opcode.COMPF:
            case Opcode.LPS: case Opcode.STI: case Opcode.SSK:
                notImplemented(Opcode.getName(opcode));
                return true;

            default:
                return false;
        }
    }

    // ================= URA =================

    private volatile Timer timer;            // null, kadar stroj ne teče
    private volatile boolean halted = false; // program se je končal ali je prišlo do napake
    private int speed = 10;                  // ukazov na milisekundo (= kHz)

    // izvede en ukaz; zazna HALT (skok sam nase)
    public void step() {
        if (halted) {
            return;
        }
        int oldPC = getPC();
        execute();
        if (getPC() == oldPC) {
            halted = true;
        }
    }

    public void start() {
        if (isRunning() || halted) {
            return;
        }
        timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    for (int i = 0; i < speed && !halted; i++) {
                        step();
                    }
                    if (halted) {
                        stop();
                    }
                }
            }, 
            0, 
            1
        );                            // vsako 1 ms
    }

    public void stop() {
        Timer t = timer;
        if (t != null) {
            t.cancel();
            timer = null;
        }
    }

    public boolean isRunning() {
        return timer != null;
    }

    public boolean isHalted() {
        return halted;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int kHz) {
        speed = Math.max(1, kHz);
    }
}