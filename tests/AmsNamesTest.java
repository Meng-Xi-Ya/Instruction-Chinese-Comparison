package local.zhcommandhints;

import java.io.StringReader;
import java.util.*;

public final class AmsNamesTest {
    public static void main(String[] args) throws Exception {
        for (int spaces : new int[]{1, 2, 4}) {
            var names = new HashMap<String, String>();
            String yaml = "ams:\n\tcarpet_translations: # comment\n\t\trule:\n\t\t\tfoo:\n\t\t\t\tname: '规则 #1'\n"
                    + "\t\t\tbar:\n\t\t\t\tname: 示例 # comment\n\t\tother:\n\t\t\tbaz:\n\t\t\t\tname: 错误";
            AmsNames.read(new StringReader(yaml.replace("\t", " ".repeat(spaces))), names::put);
            if (!names.equals(Map.of("foo", "规则 #1", "bar", "示例"))) throw new AssertionError(names);
        }
        var quoted = new HashMap<String, String>();
        AmsNames.read(new StringReader("carpet_translations:\n  rule:\n    foo:\n      name: '规则' # foo's note\n"
                + "    bar:\n      name: \"a\\\"b\"\n"), quoted::put);
        if (!quoted.equals(Map.of("foo", "规则", "bar", "a\"b"))) throw new AssertionError(quoted);
        System.out.println("AmsNamesTest passed");
    }
}
