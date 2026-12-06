package sic;

public class Opcode {

    // ===== format 1 =====
    public static final int FLOAT = 0xC0;
    public static final int FIX   = 0xC4;
    public static final int NORM  = 0xC8;
    public static final int SIO   = 0xF0;
    public static final int HIO   = 0xF4;
    public static final int TIO   = 0xF8;

    // ===== format 2 =====
    public static final int ADDR   = 0x90;
    public static final int SUBR   = 0x94;
    public static final int MULR   = 0x98;
    public static final int DIVR   = 0x9C;
    public static final int COMPR  = 0xA0;
    public static final int SHIFTL = 0xA4;
    public static final int SHIFTR = 0xA8;
    public static final int RMO    = 0xAC;
    public static final int SVC    = 0xB0;
    public static final int CLEAR  = 0xB4;
    public static final int TIXR   = 0xB8;

    // ===== format 3/4: load in store =====
    public static final int LDA  = 0x00;
    public static final int LDX  = 0x04;
    public static final int LDL  = 0x08;
    public static final int STA  = 0x0C;
    public static final int STX  = 0x10;
    public static final int STL  = 0x14;
    public static final int LDCH = 0x50;
    public static final int STCH = 0x54;
    public static final int LDB  = 0x68;
    public static final int LDS  = 0x6C;
    public static final int LDF  = 0x70;
    public static final int LDT  = 0x74;
    public static final int STB  = 0x78;
    public static final int STS  = 0x7C;
    public static final int STF  = 0x80;
    public static final int STT  = 0x84;
    public static final int STI  = 0xD4;
    public static final int STSW = 0xE8;

    // ===== format 3/4: aritmetika in bitne operacije =====
    public static final int ADD  = 0x18;
    public static final int SUB  = 0x1C;
    public static final int MUL  = 0x20;
    public static final int DIV  = 0x24;
    public static final int COMP = 0x28;
    public static final int TIX  = 0x2C;
    public static final int AND  = 0x40;
    public static final int OR   = 0x44;

    // ===== format 3/4: skoki =====
    public static final int JEQ  = 0x30;
    public static final int JGT  = 0x34;
    public static final int JLT  = 0x38;
    public static final int J    = 0x3C;
    public static final int JSUB = 0x48;
    public static final int RSUB = 0x4C;

    // ===== format 3/4: plavajoča vejica =====
    public static final int ADDF  = 0x58;
    public static final int SUBF  = 0x5C;
    public static final int MULF  = 0x60;
    public static final int DIVF  = 0x64;
    public static final int COMPF = 0x88;

    // ===== format 3/4: V/I in sistemski ukazi =====
    public static final int LPS = 0xD0;
    public static final int RD  = 0xD8;
    public static final int WD  = 0xDC;
    public static final int TD  = 0xE0;
    public static final int SSK = 0xEC;

    // ===== pomožne metode =====

    public static boolean isFormat1(int opcode) {
        switch (opcode) {
            case FLOAT: case FIX: case NORM: case SIO: case HIO: case TIO:
                return true;
            default:
                return false;
        }
    }

    public static boolean isFormat2(int opcode) {
        switch (opcode) {
            case ADDR: case SUBR: case MULR: case DIVR: case COMPR: case SHIFTL: case SHIFTR: case RMO: case SVC: case CLEAR: case TIXR:
                return true;
            default:
                return false;
        }
    }

    // ime ukaza za izpis (npr. pri napakah ali disassemblyju)
    private static final String[] NAMES = new String[256];

    static {
        // format 1
        NAMES[FLOAT] = "FLOAT";
        NAMES[FIX]   = "FIX";
        NAMES[NORM]  = "NORM";
        NAMES[SIO]   = "SIO";
        NAMES[HIO]   = "HIO";
        NAMES[TIO]   = "TIO";

        // format 2
        NAMES[ADDR]   = "ADDR";
        NAMES[SUBR]   = "SUBR";
        NAMES[MULR]   = "MULR";
        NAMES[DIVR]   = "DIVR";
        NAMES[COMPR]  = "COMPR";
        NAMES[SHIFTL] = "SHIFTL";
        NAMES[SHIFTR] = "SHIFTR";
        NAMES[RMO]    = "RMO";
        NAMES[SVC]    = "SVC";
        NAMES[CLEAR]  = "CLEAR";
        NAMES[TIXR]   = "TIXR";

        // load in store
        NAMES[LDA]  = "LDA";
        NAMES[LDX]  = "LDX";
        NAMES[LDL]  = "LDL";
        NAMES[STA]  = "STA";
        NAMES[STX]  = "STX";
        NAMES[STL]  = "STL";
        NAMES[LDCH] = "LDCH";
        NAMES[STCH] = "STCH";
        NAMES[LDB]  = "LDB";
        NAMES[LDS]  = "LDS";
        NAMES[LDF]  = "LDF";
        NAMES[LDT]  = "LDT";
        NAMES[STB]  = "STB";
        NAMES[STS]  = "STS";
        NAMES[STF]  = "STF";
        NAMES[STT]  = "STT";
        NAMES[STI]  = "STI";
        NAMES[STSW] = "STSW";

        // aritmetika in bitne operacije
        NAMES[ADD]  = "ADD";
        NAMES[SUB]  = "SUB";
        NAMES[MUL]  = "MUL";
        NAMES[DIV]  = "DIV";
        NAMES[COMP] = "COMP";
        NAMES[TIX]  = "TIX";
        NAMES[AND]  = "AND";
        NAMES[OR]   = "OR";

        // skoki
        NAMES[JEQ]  = "JEQ";
        NAMES[JGT]  = "JGT";
        NAMES[JLT]  = "JLT";
        NAMES[J]    = "J";
        NAMES[JSUB] = "JSUB";
        NAMES[RSUB] = "RSUB";

        // plavajoča vejica
        NAMES[ADDF]  = "ADDF";
        NAMES[SUBF]  = "SUBF";
        NAMES[MULF]  = "MULF";
        NAMES[DIVF]  = "DIVF";
        NAMES[COMPF] = "COMPF";

        // V/I in sistemski ukazi
        NAMES[LPS] = "LPS";
        NAMES[RD]  = "RD";
        NAMES[WD]  = "WD";
        NAMES[TD]  = "TD";
        NAMES[SSK] = "SSK";
    }

    // vrne ime ukaza ali null, če operacijska koda ni veljavna
    public static String getName(int opcode) {
        return NAMES[opcode & 0xFF];
    }
}
