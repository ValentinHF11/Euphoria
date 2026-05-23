package com.example.euphoria;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private TextView tvExpression;
    private Button btnAC;
    private Button btnBorrar;
    private Button btnPorciento;
    private Button btnDiv;
    private Button btnMul;
    private Button btnSub;
    private Button btnAdd;
    private Button btn0, btn1, btn2, btn3, btn4;
    private Button btn5, btn6, btn7, btn8, btn9;
    private Button btnPunto;
    private Button btnIgual;
    private String entradaActual   = "0";
    private String entradaAnterior = "";
    private String operador        = "";
    private boolean esperandoNum   = false;
    private boolean recienIgual    = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bindViews();
        setupListeners();
        actualizarDisplay(false);
    }


    // conecta cada variable con su elemento
    private void bindViews() {
        tvDisplay    = findViewById(R.id.tvDisplay);
        tvExpression = findViewById(R.id.tvExpression);
        btnAC        = findViewById(R.id.btnAC);
        btnBorrar    = findViewById(R.id.btnBorrar);
        btnPorciento = findViewById(R.id.btnPorciento);
        btnDiv       = findViewById(R.id.btnDiv);
        btnMul       = findViewById(R.id.btnMul);
        btnSub       = findViewById(R.id.btnSub);
        btnAdd       = findViewById(R.id.btnAdd);
        btn0         = findViewById(R.id.btn0);
        btn1         = findViewById(R.id.btn1);
        btn2         = findViewById(R.id.btn2);
        btn3         = findViewById(R.id.btn3);
        btn4         = findViewById(R.id.btn4);
        btn5         = findViewById(R.id.btn5);
        btn6         = findViewById(R.id.btn6);
        btn7         = findViewById(R.id.btn7);
        btn8         = findViewById(R.id.btn8);
        btn9         = findViewById(R.id.btn9);
        btnPunto     = findViewById(R.id.btnPunto);
        btnIgual     = findViewById(R.id.btnIgual);
    }


    // dice a cada boton que hacer cuando se presionarlo
    private void setupListeners() {

        btn0.setOnClickListener(v -> presionarNumero("0"));
        btn1.setOnClickListener(v -> presionarNumero("1"));
        btn2.setOnClickListener(v -> presionarNumero("2"));
        btn3.setOnClickListener(v -> presionarNumero("3"));
        btn4.setOnClickListener(v -> presionarNumero("4"));
        btn5.setOnClickListener(v -> presionarNumero("5"));
        btn6.setOnClickListener(v -> presionarNumero("6"));
        btn7.setOnClickListener(v -> presionarNumero("7"));
        btn8.setOnClickListener(v -> presionarNumero("8"));
        btn9.setOnClickListener(v -> presionarNumero("9"));

        btnPunto.setOnClickListener(v -> presionarPunto());
        btnIgual.setOnClickListener(v -> presionarIgual());
        btnAC.setOnClickListener(v -> presionarAC());
        btnBorrar.setOnClickListener(v -> presionarBorrar());
        btnPorciento.setOnClickListener(v -> presionarPorciento());


        btnDiv.setOnClickListener(v -> presionarOperador("/"));
        btnMul.setOnClickListener(v -> presionarOperador("x"));
        btnSub.setOnClickListener(v -> presionarOperador("-"));
        btnAdd.setOnClickListener(v -> presionarOperador("+"));
    }

    // PRESIONAR NUMERO
    private void presionarNumero(String digito) {
        animarBoton(getBotonPorDigito(digito));

        if (recienIgual) {
            // Si se acaba de ver un resultado, empezamos numero nuevo desde cero
            entradaActual   = digito;
            entradaAnterior = "";
            operador        = "";
            recienIgual     = false;
            tvExpression.setText("");
        } else if (esperandoNum) {
            // Si ya elegimos operador, este digito empieza el segundo numero
            entradaActual = digito;
            esperandoNum  = false;
        } else {
            //si es 0 lo reemplaza, si no lo agrega al final
            if (entradaActual.equals("0")) {
                entradaActual = digito;
            } else if (entradaActual.length() < 15) { // Limite de 15
                entradaActual += digito;
            }
        }
        actualizarDisplay(false);
    }


    // PRESIONAR PUNTO — agrega el punto decimal
    private void presionarPunto() {
        if (recienIgual || esperandoNum) {
            entradaActual = "0.";
            esperandoNum  = false;
            recienIgual   = false;
        } else if (!entradaActual.contains(".")) {
            // Solo agrega el punto si el numero no tiene ya uno
            entradaActual += ".";
        }
        actualizarDisplay(false);
    }


    // PRESIONAR OPERADOR
    private void presionarOperador(String op) {
        animarBoton(getBotonOperador(op));

        // Si ya habia un operador pendiente, calcula antes de continuar
        if (!operador.isEmpty() && !esperandoNum && !entradaAnterior.isEmpty()) {
            double res = calcular(
                    Double.parseDouble(entradaAnterior),
                    Double.parseDouble(entradaActual),
                    operador
            );
            if (Double.isInfinite(res) || Double.isNaN(res)) {
                mostrarError();
                return;
            }
            entradaActual = limpiarDouble(res);
            actualizarDisplay(false);
        }

        // Guarda el numero actual
        entradaAnterior = entradaActual;
        operador        = op;
        esperandoNum    = true;  //segundo número
        recienIgual     = false;

        resaltarOperador(op);
        tvExpression.setText(entradaAnterior + "  " + op);
    }


    // PRESIONAR IGUAL
    private void presionarIgual() {
        animarBoton(btnIgual);

        // Si no hay operador o primer numero, no hace nada
        if (operador.isEmpty() || entradaAnterior.isEmpty()) return;

        double n1  = Double.parseDouble(entradaAnterior);
        double n2  = Double.parseDouble(entradaActual);
        double res = calcular(n1, n2, operador);


        String expr = entradaAnterior + "  " + operador + "  " + entradaActual + "  =";

        if (Double.isInfinite(res) || Double.isNaN(res)) {
            tvExpression.setText(expr);
            mostrarError();
            return;
        }

        tvExpression.setText(expr);
        entradaActual   = limpiarDouble(res);
        operador        = "";
        entradaAnterior = "";
        esperandoNum    = false;
        recienIgual     = true;
        resaltarOperador("");
        actualizarDisplay(true);
    }


    // PRESIONAR AC
    private void presionarAC() {
        entradaActual   = "0";
        entradaAnterior = "";
        operador        = "";
        esperandoNum    = false;
        recienIgual     = false;
        resaltarOperador("");
        tvExpression.setText("");
        actualizarDisplay(false);
    }


    // PRESIONAR BORRAR
    private void presionarBorrar() {
        animarBoton(btnBorrar);

        // Si acabamos de ver un resultado o hay un error, AC completo
        if (recienIgual || entradaActual.equals("Error")) {
            presionarAC();
            return;
        }
        // Si es negativo de un digito, regresa a 0
        if (entradaActual.length() <= 1) {
            entradaActual = "0";
        } else {

            entradaActual = entradaActual.substring(0, entradaActual.length() - 1);

            if (entradaActual.equals("-")) {
                entradaActual = "0";
            }
        }
        actualizarDisplay(false);
    }


    // PRESIONAR %
    private void presionarPorciento() {
        if (entradaActual.equals("Error")) return;
        double n = Double.parseDouble(entradaActual);
        entradaActual = limpiarDouble(n / 100.0);
        actualizarDisplay(false);
    }

    // CALCULAR — realiza la operación matemática
    private double calcular(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "x": return a * b;
            case "/": return b == 0 ? Double.POSITIVE_INFINITY : a / b; // División entre 0 = error
        }
        return 0;
    }


    // LIMPIAR DECIMALES
    private String limpiarDouble(double n) {
        BigDecimal bd = new BigDecimal(n)
                .round(new MathContext(12, RoundingMode.HALF_UP)) // Redondea a 12 dígitos
                .stripTrailingZeros();
        String s = bd.toPlainString();
        if (s.length() > 15) s = String.format("%.4e", n);
        return s;
    }


    // ACTUALIZAR DISPLAY
    private void actualizarDisplay(boolean animar) {
        tvDisplay.setText(entradaActual);
        int len = entradaActual.length();
        // Reduce el tamaño de fuente si el numero es muy largo
        if (len > 12)     tvDisplay.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 32);
        else if (len > 8) tvDisplay.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 48);
        else              tvDisplay.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 64);
        if (animar) animarResultado();
    }


    // MOSTRAR ERROR
    private void mostrarError() {
        entradaActual   = "Error";
        operador        = "";
        entradaAnterior = "";
        esperandoNum    = false;
        recienIgual     = false;
        resaltarOperador("");
        tvDisplay.setText("Error");
        tvDisplay.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 48);
        ObjectAnimator shake = ObjectAnimator.ofFloat(
                tvDisplay, "translationX",
                0f, -18f, 18f, -14f, 14f, -8f, 8f, 0f);
        shake.setDuration(400);
        shake.start();
    }


    // ANIMAR BOTON
    private void animarBoton(View btn) {
        if (btn == null) return;
        AnimatorSet set = new AnimatorSet();
        ObjectAnimator sx = ObjectAnimator.ofFloat(btn, "scaleX", 1f, 0.88f, 1f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(btn, "scaleY", 1f, 0.88f, 1f);
        sx.setDuration(180);
        sy.setDuration(180);
        sx.setInterpolator(new OvershootInterpolator(3f));
        sy.setInterpolator(new OvershootInterpolator(3f));
        set.playTogether(sx, sy);
        set.start();
    }


    // ANIMAR RESULTADO
    private void animarResultado() {
        ObjectAnimator sx = ObjectAnimator.ofFloat(tvDisplay, "scaleX", 0.85f, 1f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(tvDisplay, "scaleY", 0.85f, 1f);
        ObjectAnimator al = ObjectAnimator.ofFloat(tvDisplay, "alpha", 0.4f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(sx, sy, al);
        set.setDuration(250);
        set.setInterpolator(new OvershootInterpolator(2f));
        set.start();
    }


    // RESALTAR OPERADOR
    private void resaltarOperador(String op) {
        int colorNormal = ContextCompat.getColor(this, R.color.op_normal);
        int colorActivo = ContextCompat.getColor(this, R.color.op_activo);
        int bgNormal    = ContextCompat.getColor(this, R.color.op_bg);
        int bgActivo    = ContextCompat.getColor(this, R.color.op_bg_activo);

        //regresa todos los operadores a su color normal
        for (Button b : new Button[]{btnDiv, btnMul, btnSub, btnAdd}) {
            b.setTextColor(colorNormal);
            b.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(bgNormal));
        }

        // resalta
        Button activo = getBotonOperador(op);
        if (activo != null) {
            activo.setTextColor(colorActivo);
            activo.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(bgActivo));
        }
    }


    //TOMAR BOTON OPERADOR
    private Button getBotonOperador(String op) {
        switch (op) {
            case "/": return btnDiv;
            case "x": return btnMul;
            case "-": return btnSub;
            case "+": return btnAdd;
        }
        return null;
    }


    //TOMA BOTON POR DIGITO
    private Button getBotonPorDigito(String d) {
        switch (d) {
            case "0": return btn0; case "1": return btn1;
            case "2": return btn2; case "3": return btn3;
            case "4": return btn4; case "5": return btn5;
            case "6": return btn6; case "7": return btn7;
            case "8": return btn8; case "9": return btn9;
        }
        return null;
    }
}