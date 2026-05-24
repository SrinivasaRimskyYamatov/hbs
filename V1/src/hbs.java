import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import parser.*;
import ast.*;
import compiler.*;

public class hbs {

    private static void usage() {

        System.out.println(
            "HariboteScript Compiler"
        );

        System.out.println(
            "usage: java hbs file.hbs"
        );
    }

    public static void main(
        String[] args
    ) {

        try {

            if(args.length != 1) {

                usage();

                return;
            }

            String inputFile =
                args[0];

            if(
                !inputFile.endsWith(
                    ".hbs"
                )
            ) {

                System.out.println(
                    "error: input must be .hbs"
                );

                return;
            }

            Path sourcePath =
                Path.of(inputFile);

            if(
                !Files.exists(
                    sourcePath
                )
            ) {

                System.out.println(
                    "error: file not found"
                );

                return;
            }

            System.out.println(
                "[1/4] Reading source..."
            );

            String source =
                Files.readString(
                    sourcePath
                );

            System.out.println(
                "[2/4] Lexical analysis..."
            );

            Lexer lexer =
                new Lexer(source);

            List<Token> tokens =
                lexer.tokenize();

            System.out.println(
                "[3/4] Parsing..."
            );

            Parser parser =
                new Parser(tokens);

            ProgramNode program =
                parser.parseProgram();

            System.out.println(
                "[4/4] Generating C..."
            );

            CGenerator generator =
                new CGenerator();

            String cSource =
                generator.generate(
                    program
                );

            String outputFile =
                inputFile.substring(
                    0,
                    inputFile.length()-4
                )
                + ".c";

            Files.writeString(
                Path.of(outputFile),
                cSource
            );

            System.out.println(
                "Success."
            );

            System.out.println(
                "Output: "
                + outputFile
            );

        }
        catch(Exception e) {

            System.out.println(
                "Compile error:"
            );

            System.out.println(
                e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
