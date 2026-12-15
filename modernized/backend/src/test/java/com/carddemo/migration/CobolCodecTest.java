package com.carddemo.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CobolCodecTest {

    @Test
    void zonedDecimalWithOverpunchedSign() {
        assertThat(CobolCodec.zoned("00000019400{", 2)).isEqualByComparingTo("1940.00");
        assertThat(CobolCodec.zoned("00000001940A", 2)).isEqualByComparingTo("194.01");
        assertThat(CobolCodec.zoned("0000000050}", 2)).isEqualByComparingTo("-5.00");
        assertThat(CobolCodec.zoned("0000000050J", 2)).isEqualByComparingTo("-5.01");
        assertThat(CobolCodec.zoned("0000000123", 2)).isEqualByComparingTo("1.23");
        assertThat(CobolCodec.zoned("   ", 2)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void packedDecimal() {
        byte[] positive = {0x00, 0x12, 0x34, 0x5C};
        byte[] negative = {0x00, 0x12, 0x34, 0x5D};
        byte[] unsigned = {0x27, 0x4F};
        assertThat(CobolCodec.packed(positive, 0, 4, 2)).isEqualByComparingTo("123.45");
        assertThat(CobolCodec.packed(negative, 0, 4, 2)).isEqualByComparingTo("-123.45");
        assertThat(CobolCodec.packed(unsigned, 0, 2, 0)).isEqualByComparingTo("274");
    }

    @Test
    void bigEndianBinary() {
        assertThat(CobolCodec.binary(new byte[] {0, 0, 0, 50}, 0, 4)).isEqualTo(50);
        assertThat(CobolCodec.binary(new byte[] {(byte) 0xFF, (byte) 0xFF}, 0, 2)).isEqualTo(-1);
        assertThat(CobolCodec.binary(new byte[] {0, 0, 0, 0, 0, 0, 1, 0}, 0, 8)).isEqualTo(256);
    }

    @Test
    void ebcdicCodePage037() {
        byte[] text = {(byte) 0xC1, (byte) 0xC4, (byte) 0xD4, (byte) 0xC9, (byte) 0xD5, (byte) 0xF0, (byte) 0xF0,
                (byte) 0xF1};
        assertThat(CobolCodec.ebcdic(text, 0, text.length)).isEqualTo("ADMIN001");
    }

    @org.junit.jupiter.api.Test
    void lowValuesDecodeAsSpaces() {
        byte[] data = {(byte) 0xC1, 0x00, 0x00, (byte) 0xC2};
        org.assertj.core.api.Assertions.assertThat(CobolCodec.ebcdic(data, 0, 4)).isEqualTo("A  B");
    }
}
