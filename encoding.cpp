#include <bits/stdc++.h>
using namespace std;

void Unipolar(string bin)
{
    string ans = "";

    for (char c : bin)
        cout << c << " ";
    cout << endl;

    for (int i = 0; i < bin.size(); i++)
    {
        if (bin[i] == '1')
        {
            ans += "`````";
        }
        else
        {
            ans += "_____";
        }
    }

    cout << ans << endl;
}

void Polar_NRZ_L(string bin)
{
    string ans = "";

    for (char c : bin)
        cout << c << " ";
    cout << endl;

    for (int i = 0; i < bin.size(); i++)
    {
        if (bin[i] == '1')
        {
            ans += "`````";
        }
        else
        {
            ans += "_____";
        }
    }

    cout << ans << endl;
}

void Polar_NRZ_I(string bin)
{
    string ans = "";
    bool high = true;

    for (char c : bin)
        cout << c << " ";
    cout << endl;

    for (int i = 0; i < bin.size(); i++)
    {
        if (bin[i] == '1')
            high = !high;

        if (high)
            ans += "`````";
        else
            ans += "_____";
    }

    cout << ans << endl;
}

void Bipolar(string bin)
{
    string ans = "";
    bool positive = true;

    for (char c : bin)
        cout << c << " ";
    cout << endl;

    for (int i = 0; i < bin.size(); i++)
    {
        if (bin[i] == '0')
        {
            ans += "-----";
        }
        else
        {
            if (positive)
                ans += "`````";
            else
                ans += "_____";

            positive = !positive;
        }
    }

    cout << ans << endl;
}

void Manchester(string bin)
{
    string ans = "";

    for (char c : bin)
        cout << c << " ";
    cout << endl;

    for (char c : bin)
    {
        if (c == '0')
            ans += "`````|_____";
        else
            ans += "_____|`````";
    }

    cout << ans << endl;
}

void Differential_Manchester(string bin)
{
    string ans = "";
    bool high = true;

    for (char c : bin)
        cout << c << " ";
    cout << endl;

    for (char c : bin)
    {
        if (c == '0')
            high = !high;

        if (high)
            ans += "`````|_____";
        else
            ans += "_____|`````";

        high = !high;
    }

    cout << ans << endl;
}

int main()
{
    int ch;
    string bin;

    while (true)
    {
        cout << "\n===== Line Encoding =====\n";
        cout << "1. Unipolar NRZ\n";
        cout << "2. Polar NRZ-L\n";
        cout << "3. Polar NRZ-I\n";
        cout << "4. Bipolar (AMI)\n";
        cout << "5. Manchester\n";
        cout << "6. Differential Manchester\n";
        cout << "0. Exit\n";
        cout << "Enter Choice : ";

        cin >> ch;

        if (ch == 0)
            break;

        cout << "Enter Binary String : ";
        cin >> bin;

        switch (ch)
        {
        case 1:
            Unipolar(bin);
            break;

        case 2:
            Polar_NRZ_L(bin);
            break;

        case 3:
            Polar_NRZ_I(bin);
            break;

        case 4:
            Bipolar(bin);
            break;

        case 5:
            Manchester(bin);
            break;

        case 6:
            Differential_Manchester(bin);
            break;

        default:
            cout << "Invalid Choice\n";
        }
    }

    return 0;
}