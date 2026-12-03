// One binary string from the input together with the numbers for comparison.
// They are calculated once (in Group6.calculateValues), so sorting never has to look at the
// characters again.
public class BinaryNum {
    // the original binary string, exactly as it was read (this is what gets written to the output file)
    public String binaryString;

    // value: the sum of the odd numbers the string encodes.
    // numberOfOnes: how many 1's the string has
    // length: how many characters the string has
    public int value;
    public int numberOfOnes;
    public int length;

    // constructor to create a BinaryNum object with the given binary string and its associated values
    public BinaryNum(String binaryString, int value, int numberOfOnes, int length) {
        this.binaryString = binaryString;
        this.value = value;
        this.numberOfOnes = numberOfOnes;
        this.length = length;
    }
    
}
