package com.game;

import com.game.utils.EAD;

import javax.script.ScriptException;

public class T {

    public static void main(String[] args) throws ScriptException {
        System.out.println(EAD.encrypt("O687M92JIKAFW0RGBSPU3NTQEHY4ZC1DXL5V",EAD.decrypt("O687M92JIKAFW0RGBSPU3NTQEHY4ZC1DXL5VO7GOO5O8HO84O84O77O7KO78O7IOO5O6TOO5O8HO8YO84OO5O6IOO5O7MO8HO7JO7JO7FO77O72O8ZOO5O6TOO5O8HO8YO84OO5O7S")));
    }

}
