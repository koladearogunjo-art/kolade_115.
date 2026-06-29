package com.example.mycalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView display;
    private GridLayout advancedPanel;
    private Button btnToggle;

    private String displayText = "";
    private String currentInput = "";
    private double firstValue = 0;
    private String currentOperator = "";
    private double memoryValue = 0;
    private boolean isPanelExpanded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);
        advancedPanel = findViewById(R.id.advanced_panel);
        btnToggle = findViewById(R.id.btn_toggle);

        btnToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPanelExpanded) {
                    advancedPanel.setVisibility(View.GONE);
                    btnToggle.setText("Show Scientific Panel (Large)");
                } else {
                    advancedPanel.setVisibility(View.VISIBLE);
                    btnToggle.setText("Hide Scientific Panel (Small)");
                }
                isPanelExpanded = !isPanelExpanded;
            }
        });

        int[] buttonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
                R.id.btn_dot, R.id.btn_clear, R.id.btn_add, R.id.btn_subtract,
                R.id.btn_multiply, R.id.btn_divide, R.id.btn_equal,
                R.id.btn_mPlus, R.id.btn_mMinus, R.id.btn_fact,
                R.id.btn_perm, R.id.btn_comb,
                R.id.btn_sin, R.id.btn_cos, R.id.btn_tan,
                R.id.btn_sinInv, R.id.btn_cosInv, R.id.btn_tanInv,
                R.id.btn_sqrt, R.id.btn_power, R.id.btn_pi
        };

        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(this);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        // Numbers and Decimal Input
        if (id == R.id.btn_0 || id == R.id.btn_1 || id == R.id.btn_2 || id == R.id.btn_3 ||
                id == R.id.btn_4 || id == R.id.btn_5 || id == R.id.btn_6 || id == R.id.btn_7 ||
                id == R.id.btn_8 || id == R.id.btn_9 || id == R.id.btn_dot) {

            String text = ((Button) v).getText().toString();
            if (text.equals(".") && currentInput.contains(".")) return;

            currentInput += text;
            displayText += text;
            display.setText(displayText);

            // Constant Pi (π)
        } else if (id == R.id.btn_pi) {
            currentInput = String.valueOf(Math.PI);
            displayText += "π";
            display.setText(displayText);

            // Clear Action
        } else if (id == R.id.btn_clear) {
            currentInput = "";
            displayText = "";
            firstValue = 0;
            currentOperator = "";
            display.setText("0");

            // Two-value Operators (+, -, *, /, nPr, nCr, x^y)
        } else if (id == R.id.btn_add || id == R.id.btn_subtract || id == R.id.btn_multiply ||
                id == R.id.btn_divide || id == R.id.btn_perm || id == R.id.btn_comb || id == R.id.btn_power) {

            if (!currentInput.isEmpty()) {
                firstValue = Double.parseDouble(currentInput);
                currentOperator = ((Button) v).getText().toString();

                // Show operation symbol live on display screen
                displayText += " " + currentOperator + " ";
                display.setText(displayText);
                currentInput = "";
            }

            // Instant Single-Value Functions (Trig, Factorial, Square Root)
        } else if (id == R.id.btn_fact || id == R.id.btn_sin || id == R.id.btn_cos || id == R.id.btn_tan ||
                id == R.id.btn_sinInv || id == R.id.btn_cosInv || id == R.id.btn_tanInv || id == R.id.btn_sqrt) {

            if (!currentInput.isEmpty()) {
                double val = Double.parseDouble(currentInput);
                double result = 0;

                if (id == R.id.btn_fact) {
                    result = factorial((int) val);
                } else if (id == R.id.btn_sqrt) {
                    result = Math.sqrt(val);
                } else if (id == R.id.btn_sin) {
                    result = Math.sin(Math.toRadians(val));
                } else if (id == R.id.btn_cos) {
                    result = Math.cos(Math.toRadians(val));
                } else if (id == R.id.btn_tan) {
                    result = Math.tan(Math.toRadians(val));
                } else if (id == R.id.btn_sinInv) {
                    result = Math.toDegrees(Math.asin(val));
                } else if (id == R.id.btn_cosInv) {
                    result = Math.toDegrees(Math.acos(val));
                } else if (id == R.id.btn_tanInv) {
                    result = Math.toDegrees(Math.atan(val));
                }

                currentInput = String.valueOf(result);
                displayText = currentInput;
                display.setText(displayText);
            }

            // Memory Logic
        } else if (id == R.id.btn_mPlus) {
            if (!currentInput.isEmpty()) memoryValue += Double.parseDouble(currentInput);
        } else if (id == R.id.btn_mMinus) {
            if (!currentInput.isEmpty()) memoryValue -= Double.parseDouble(currentInput);

            // Compute Equals
        } else if (id == R.id.btn_equal) {
            if (!currentInput.isEmpty() && !currentOperator.isEmpty()) {
                double secondValue = Double.parseDouble(currentInput);
                double finalResult = 0;

                switch (currentOperator) {
                    case "+": finalResult = firstValue + secondValue; break;
                    case "-": finalResult = firstValue - secondValue; break;
                    case "*": finalResult = firstValue * secondValue; break;
                    case "xʸ": finalResult = Math.pow(firstValue, secondValue); break;
                    case "/":
                        if (secondValue != 0) finalResult = firstValue / secondValue;
                        else { display.setText("Error"); return; }
                        break;
                    case "nPr": finalResult = permutation((int) firstValue, (int) secondValue); break;
                    case "nCr": finalResult = combination((int) firstValue, (int) secondValue); break;
                }

                currentInput = String.valueOf(finalResult);
                displayText = currentInput;
                display.setText(displayText);
                currentOperator = "";
            }
        }
    }

    private double factorial(int n) {
        if (n < 0) return 0;
        double fact = 1;
        for (int i = 1; i <= n; i++) fact *= i;
        return fact;
    }

    private double permutation(int n, int r) {
        if (n < r) return 0;
        return factorial(n) / factorial(n - r);
    }

    private double combination(int n, int r) {
        if (n < r) return 0;
        return factorial(n) / (factorial(r) * factorial(n - r));
    }
}