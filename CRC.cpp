#include <iostream>
#include <string>
using namespace std;

string division(string data, string divider)
{
    int n = data.length();
    int m = divider.length();

    for (int i = 0; i <= n - m; i++)
    {
        if (data[i] == '1')
        {
            for (int j = 0; j < m; j++)
            {
                data[i + j] = (data[i + j] == divider[j]) ? '0' : '1';
            }
        }
    }
    return data.substr(n - m + 1);
}

int main()
{
    string data, generator;

    cout << "Enter data bits: ";
    cin >> data;

    cout << "Enter generator bits: ";
    cin >> generator;

    int r = generator.length() - 1;
    string appendedData = data + string(r, '0');

    cout << "\nDatabits after appending " << r << " zeros: "<< appendedData << endl;

    string remainder = division(appendedData, generator);
    cout << "CRC Remainder: " << remainder << endl;

    string transmittedData = data + remainder;
    cout << "Transmitted data: " << transmittedData << endl;

    string changetransmitteddata ;
    cout<<"Enter the transmitteddata to be changed :";
    cin>>changetransmitteddata;
    cout<<"The changed transmitted bit : " <<changetransmitteddata<<endl;
    string receiverRemainder = division(changetransmitteddata, generator);
    cout << "\nReceiver Remainder: " << receiverRemainder << endl;
    bool check = false;

    for (char bit : receiverRemainder)
    {
        if (bit == '1')
        {
            check = true;
            break;
        }
    }
    if (check)
        cout << "Error detected during transmission!" << endl;
    else
        cout << "No error detected." << endl;

    return 0;
}